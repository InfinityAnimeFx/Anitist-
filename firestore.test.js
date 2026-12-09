const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_creator_01";
const BOB_UID = "bob_artist_02";
const CHARLIE_UID = "charlie_editor_03";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

function validProfilePayload(uid, username, ts = pastDate(10000)) {
  return {
    userId: uid,
    username,
    displayName: "Kuro Artist",
    creatorRole: "Illustrator",
    bio: "Sumi-e anime art & character sheets.",
    avatarData: "drawable:img_art_ink_ronin",
    coverData: "drawable:img_art_cyber_shrine",
    followersCount: 0,
    followingCount: 0,
    postsCount: 0,
    totalLikesCount: 0,
    visibility: "public",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validPostPayload(authorId, ts = pastDate(10000)) {
  return {
    authorId,
    authorUsername: "kuro_ink",
    authorDisplayName: "Kuro Artist",
    authorRole: "Illustrator",
    authorAvatar: "drawable:img_art_ink_ronin",
    postType: "artwork",
    title: "Crimson Torii Rain",
    caption: "Midnight ink study inspired by classic Kyoto shrines. #animeart #sumie",
    mediaData: "drawable:img_art_cyber_shrine",
    category: "Anime Art",
    hashtags: ["animeart", "sumie"],
    likesCount: 0,
    commentsCount: 0,
    visibility: "public",
    createdAt: ts,
    updatedAt: ts,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users are denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("creatorProfiles").where("visibility", "==", "public").get());
  await assertFails(unauth.collection("posts").where("visibility", "==", "public").get());
  await assertFails(unauth.collection("reels").where("visibility", "==", "public").get());
  await assertFails(unauth.collection("collabs").where("visibility", "==", "public").get());
  await assertFails(unauth.collection("creatorProfiles").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, "kuro_ink")));
});

test("CreatorProfile: owner create/edit, peer follower +/-1, ghost field & tamper rejections", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();

  // Brand-new owner can read non-existent own profile before onboarding completes
  await assertSucceeds(alice.collection("creatorProfiles").doc(ALICE_UID).get());

  // Valid create
  await assertSucceeds(alice.collection("creatorProfiles").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, "kuro_ink")));

  // Reject @DocumentId 'id' leakage or ghost field
  await assertFails(
    bob.collection("creatorProfiles").doc(BOB_UID).set({
      ...validProfilePayload(BOB_UID, "bob_manga"),
      id: BOB_UID,
    })
  );
  await assertFails(
    bob.collection("creatorProfiles").doc(BOB_UID).set({
      ...validProfilePayload(BOB_UID, "bob_manga"),
      isVerified: true,
    })
  );

  // Reject tampered future timestamp
  await assertFails(
    bob.collection("creatorProfiles").doc(BOB_UID).set(validProfilePayload(BOB_UID, "bob_manga", new Date(Date.now() + 60000)))
  );

  // Owner partial edit succeeds
  await assertSucceeds(
    alice.collection("creatorProfiles").doc(ALICE_UID).update({
      bio: "Updated minimalist manga ink portfolio.",
      updatedAt: pastDate(1000),
    })
  );

  // Peer follow counter +1 succeeds, +5 fails, bio hijack fails
  await assertSucceeds(
    bob.collection("creatorProfiles").doc(ALICE_UID).update({
      followersCount: 1,
      updatedAt: pastDate(900),
    })
  );
  await assertFails(
    bob.collection("creatorProfiles").doc(ALICE_UID).update({
      followersCount: 10,
      updatedAt: pastDate(800),
    })
  );
  await assertFails(
    bob.collection("creatorProfiles").doc(ALICE_UID).update({
      bio: "Hacked bio",
      updatedAt: pastDate(800),
    })
  );

  // Filtered list query succeeds, unfiltered list fails
  await assertSucceeds(bob.collection("creatorProfiles").where("visibility", "==", "public").get());
  await assertFails(bob.collection("creatorProfiles").get());
});

test("Private user settings, bookmarks, following, blocked, and notifications isolation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(8000);

  // Private settings owner-only
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("private").doc("settings").set({
      userId: ALICE_UID,
      privateAccount: false,
      allowDirectMessages: true,
      notificationsEnabled: true,
      showActivityStatus: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("private").doc("settings").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("private").get());

  // Bookmarks, following, blocked owner-only
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("bookmarks").doc("post_1").set({
      postId: "post_1",
      postTitle: "Crimson Torii Rain",
      createdAt: ts,
    })
  );
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("bookmarks").get());

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("following").doc(BOB_UID).set({
      targetUserId: BOB_UID,
      targetUsername: "bob_manga",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("blocked").doc(CHARLIE_UID).set({
      targetUserId: CHARLIE_UID,
      targetUsername: "charlie_spam",
      reason: "Spam",
      createdAt: ts,
    })
  );
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("blocked").get());

  // Peer creates notification for Alice; only Alice can read & mark read
  await assertSucceeds(
    bob.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").set({
      actorId: BOB_UID,
      actorUsername: "bob_manga",
      type: "follow",
      targetId: BOB_UID,
      message: "@bob_manga started following your studio.",
      read: false,
      createdAt: ts,
    })
  );
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("notifications").get());
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("notifications").get());
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").update({ read: true })
  );
});

test("Posts, likes, and nested comments parity & security", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(8000);

  // Create post
  await assertSucceeds(alice.collection("posts").doc("post_1").set(validPostPayload(ALICE_UID, ts)));

  // Query alignment
  await assertSucceeds(bob.collection("posts").where("visibility", "==", "public").get());
  await assertFails(bob.collection("posts").get());

  // Author edits caption; Bob cannot edit caption or delete
  await assertSucceeds(
    alice.collection("posts").doc("post_1").update({
      caption: "Updated caption with brush notes.",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    bob.collection("posts").doc("post_1").update({
      caption: "Hijacked",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(bob.collection("posts").doc("post_1").delete());

  // Bob likes post + increments likesCount by 1
  await assertSucceeds(
    bob.collection("posts").doc("post_1").collection("likes").doc(BOB_UID).set({
      userId: BOB_UID,
      createdAt: pastDate(900),
    })
  );
  await assertSucceeds(
    bob.collection("posts").doc("post_1").update({
      likesCount: 1,
      updatedAt: pastDate(900),
    })
  );

  // Bob comments & Alice replies
  await assertSucceeds(
    bob.collection("posts").doc("post_1").collection("comments").doc("c_1").set({
      parentId: "post_1",
      authorId: BOB_UID,
      authorUsername: "bob_manga",
      authorAvatar: "",
      parentCommentId: "",
      text: "Incredible vermilion lighting!",
      visibility: "public",
      createdAt: pastDate(800),
    })
  );
  await assertSucceeds(
    alice.collection("posts").doc("post_1").collection("comments").doc("c_2").set({
      parentId: "post_1",
      authorId: ALICE_UID,
      authorUsername: "kuro_ink",
      authorAvatar: "",
      parentCommentId: "c_1",
      text: "Thank you so much!",
      visibility: "public",
      createdAt: pastDate(700),
    })
  );
  await assertSucceeds(
    alice.collection("posts").doc("post_1").collection("comments").where("visibility", "==", "public").get()
  );
  // Comment on non-existent post fails
  await assertFails(
    bob.collection("posts").doc("missing_post").collection("comments").doc("c_x").set({
      parentId: "missing_post",
      authorId: BOB_UID,
      authorUsername: "bob_manga",
      authorAvatar: "",
      parentCommentId: "",
      text: "Orphan comment",
      visibility: "public",
      createdAt: pastDate(700),
    })
  );
});

test("Reels create, query, and engagement rules", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(8000);

  await assertSucceeds(
    alice.collection("reels").doc("reel_1").set({
      authorId: ALICE_UID,
      authorUsername: "kuro_ink",
      authorDisplayName: "Kuro Artist",
      authorAvatar: "",
      title: "Sumi-e Ink Speedpaint",
      caption: "60-second ink brush breakdown",
      videoUri: "",
      coverMedia: "drawable:img_art_ink_ronin",
      audioTrack: "Tokyo Midnight Lo-Fi",
      motionStyle: "ken_burns",
      hashtags: ["speedpaint", "anime"],
      likesCount: 0,
      commentsCount: 0,
      visibility: "public",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(bob.collection("reels").where("visibility", "==", "public").get());
  await assertFails(bob.collection("reels").get());
  await assertSucceeds(
    bob.collection("reels").doc("reel_1").update({
      likesCount: 1,
      updatedAt: pastDate(500),
    })
  );
});

test("Collabs terminal state lock & CollabRequests participant isolation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlie = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const ts = pastDate(8000);

  await assertSucceeds(
    alice.collection("collabs").doc("collab_1").set({
      authorId: ALICE_UID,
      authorUsername: "kuro_ink",
      authorDisplayName: "Kuro Artist",
      authorAvatar: "",
      title: "Neo-Edo One-Shot Manga",
      description: "Looking for a colorist and storyboarder for a 24-page cyberpunk manga.",
      genreTag: "Cyberpunk",
      rolesNeeded: ["Colorist", "Storyboarder"],
      memberUids: [ALICE_UID],
      status: "open",
      visibility: "public",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob requests to join
  await assertSucceeds(
    bob.collection("collabRequests").doc("req_1").set({
      collabId: "collab_1",
      collabTitle: "Neo-Edo One-Shot Manga",
      requestType: "join_request",
      senderId: BOB_UID,
      senderUsername: "bob_manga",
      recipientId: ALICE_UID,
      recipientUsername: "kuro_ink",
      role: "Colorist",
      message: "Would love to handle cel shading and atmospheric lighting!",
      status: "pending",
      participantUids: [BOB_UID, ALICE_UID],
      createdAt: pastDate(4000),
      updatedAt: pastDate(4000),
    })
  );

  // Charlie cannot read Alice/Bob's collab request
  await assertFails(charlie.collection("collabRequests").doc("req_1").get());
  await assertSucceeds(
    alice.collection("collabRequests").where("participantUids", "array-contains", ALICE_UID).get()
  );

  // Bob cannot self-accept; Alice (recipient) can accept once
  await assertFails(
    bob.collection("collabRequests").doc("req_1").update({
      status: "accepted",
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    alice.collection("collabRequests").doc("req_1").update({
      status: "accepted",
      updatedAt: pastDate(1000),
    })
  );
  // Terminal lock on accepted request
  await assertFails(
    alice.collection("collabRequests").doc("req_1").update({
      status: "declined",
      updatedAt: pastDate(500),
    })
  );

  // Alice adds Bob & closes collab -> terminal closed lock prevents further edits
  await assertSucceeds(
    alice.collection("collabs").doc("collab_1").update({
      memberUids: [ALICE_UID, BOB_UID],
      status: "closed",
      updatedAt: pastDate(600),
    })
  );
  await assertFails(
    alice.collection("collabs").doc("collab_1").update({
      status: "open",
      updatedAt: pastDate(400),
    })
  );
});

test("Direct Messages participant isolation & Reports immutability", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlie = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const ts = pastDate(8000);
  const convId = `${ALICE_UID}_${BOB_UID}`;

  // Participant can check existence before creating conversation; third party is denied
  await assertSucceeds(alice.collection("conversations").doc(convId).get());
  await assertFails(charlie.collection("conversations").doc(convId).get());

  await assertSucceeds(
    alice.collection("conversations").doc(convId).set({
      participantUids: [ALICE_UID, BOB_UID],
      userAId: ALICE_UID,
      userAUsername: "kuro_ink",
      userBId: BOB_UID,
      userBUsername: "bob_manga",
      lastMessage: "Hey! Loved your latest ink spread.",
      lastSenderId: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    alice.collection("conversations").doc(convId).collection("messages").doc("msg_1").set({
      conversationId: convId,
      senderId: ALICE_UID,
      senderUsername: "kuro_ink",
      participantUids: [ALICE_UID, BOB_UID],
      text: "Hey! Loved your latest ink spread.",
      createdAt: pastDate(5000),
    })
  );

  // Bob can read & query messages; Charlie is denied
  await assertSucceeds(
    bob.collection("conversations").where("participantUids", "array-contains", BOB_UID).get()
  );
  await assertSucceeds(
    bob.collection("conversations").doc(convId).collection("messages").where("participantUids", "array-contains", BOB_UID).get()
  );
  await assertFails(charlie.collection("conversations").doc(convId).get());
  await assertFails(charlie.collection("conversations").doc(convId).collection("messages").doc("msg_1").get());

  // Moderation report: reporter can create & read own, cannot update/delete, others cannot read
  await assertSucceeds(
    alice.collection("reports").doc("rep_1").set({
      reporterId: ALICE_UID,
      targetType: "post",
      targetId: "post_1",
      reason: "Spam",
      details: "Duplicate promotional link.",
      createdAt: pastDate(1000),
    })
  );
  await assertSucceeds(alice.collection("reports").where("reporterId", "==", ALICE_UID).get());
  await assertFails(bob.collection("reports").doc("rep_1").get());
  await assertFails(alice.collection("reports").doc("rep_1").delete());
});
