const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validTranslation(userId, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    userId,
    sourceText: "Hola, ¿cómo estás?",
    sourceLanguage: "es",
    translatedText: "Hi, how are you?",
    targetLanguage: "en",
    phoneticGuide: "hai, hau ar yu?",
    formality: "Casual",
    nuanceTip: "Warm everyday greeting.",
    encouragement: "¡Muy bien!",
    emotion: "ENCOURAGING",
    bookmarked: false,
    timestampMs: Date.now() - 5000,
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

function validLessonProgress(userId, lessonId, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    userId,
    lessonId,
    lessonTitle: "Short & Long A",
    bestAccuracy: 88,
    bestFluency: 82,
    attemptsCount: 3,
    completed: true,
    lastPracticedMs: Date.now() - 5000,
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

function validWeakSound(userId, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    userId,
    soundLabel: "Short I /ɪ/",
    hitCount: 2,
    lastTip: "Relax your lips slightly compared to Spanish 'i'.",
    exampleWord: "ship",
    updatedMs: Date.now() - 5000,
    createdAt: past,
    updatedAt: past,
    ...overrides,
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

test("Unauthenticated users cannot read or write any user collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection(`users/${ALICE_UID}/translations`).get());
  await assertFails(
    unauth
      .doc(`users/${ALICE_UID}/translations/t_1`)
      .set(validTranslation(ALICE_UID))
  );
  await assertFails(
    unauth.collection(`users/${ALICE_UID}/lesson_progress`).get()
  );
  await assertFails(unauth.collection(`users/${ALICE_UID}/weak_sounds`).get());
  await assertFails(unauth.collection("users").get());
});

test("Owner can create, read, list, bookmark-update, and delete translations", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = alice.doc(`users/${ALICE_UID}/translations/t_1`);

  await assertSucceeds(ref.set(validTranslation(ALICE_UID)));
  await assertSucceeds(ref.get());
  await assertSucceeds(
    alice
      .collection(`users/${ALICE_UID}/translations`)
      .orderBy("timestampMs", "desc")
      .limit(120)
      .get()
  );

  // Valid bookmarked partial update
  await assertSucceeds(
    ref.update({
      bookmarked: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    ref.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject modifying sourceText via update
  await assertFails(
    ref.update({
      sourceText: "Tampered text",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(ref.delete());
});

test("Translations reject invalid fields, extra @DocumentId id, future timestamps, and bad emotions", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Extra id key (forbidden with @DocumentId)
  await assertFails(
    alice
      .doc(`users/${ALICE_UID}/translations/t_bad_id`)
      .set(validTranslation(ALICE_UID, { id: "t_bad_id" }))
  );

  // Future createdAt timestamp
  await assertFails(
    alice
      .doc(`users/${ALICE_UID}/translations/t_future`)
      .set(validTranslation(ALICE_UID, { createdAt: new Date(Date.now() + 60000) }))
  );

  // Invalid emotion enum
  await assertFails(
    alice
      .doc(`users/${ALICE_UID}/translations/t_emo`)
      .set(validTranslation(ALICE_UID, { emotion: "ANGRY" }))
  );

  // Oversized sourceText
  await assertFails(
    alice
      .doc(`users/${ALICE_UID}/translations/t_big`)
      .set(validTranslation(ALICE_UID, { sourceText: "a".repeat(5001) }))
  );

  // Wrong owner userId inside payload
  await assertFails(
    alice
      .doc(`users/${ALICE_UID}/translations/t_spoof`)
      .set(validTranslation(BOB_UID))
  );
});

test("Cross-user isolation blocks reading, modifying, or deleting another user's data", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const admin = ctx.firestore();
    await admin
      .doc(`users/${BOB_UID}/translations/bob_t1`)
      .set(validTranslation(BOB_UID));
    await admin
      .doc(`users/${BOB_UID}/lesson_progress/vw_ae`)
      .set(validLessonProgress(BOB_UID, "vw_ae"));
    await admin
      .doc(`users/${BOB_UID}/weak_sounds/short_i`)
      .set(validWeakSound(BOB_UID));
  });

  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(alice.doc(`users/${BOB_UID}/translations/bob_t1`).get());
  await assertFails(
    alice
      .doc(`users/${BOB_UID}/translations/bob_t1`)
      .update({ bookmarked: true, updatedAt: new Date(Date.now() - 1000) })
  );
  await assertFails(alice.doc(`users/${BOB_UID}/translations/bob_t1`).delete());
  await assertFails(alice.doc(`users/${BOB_UID}/lesson_progress/vw_ae`).get());
  await assertFails(alice.doc(`users/${BOB_UID}/weak_sounds/short_i`).get());
});

test("Owner can manage lesson_progress with bounds & immutability enforcement", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = alice.doc(`users/${ALICE_UID}/lesson_progress/vw_ae`);

  await assertSucceeds(ref.set(validLessonProgress(ALICE_UID, "vw_ae")));
  await assertSucceeds(
    alice
      .collection(`users/${ALICE_UID}/lesson_progress`)
      .orderBy("lastPracticedMs", "desc")
      .get()
  );

  // Valid progress update
  await assertSucceeds(
    ref.update({
      bestAccuracy: 94,
      attemptsCount: 4,
      lastPracticedMs: Date.now() - 500,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject accuracy > 100
  await assertFails(
    ref.update({
      bestAccuracy: 105,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject mismatched lessonId
  await assertFails(
    alice
      .doc(`users/${ALICE_UID}/lesson_progress/vw_i`)
      .set(validLessonProgress(ALICE_UID, "other_id"))
  );
});

test("Owner can manage weak_sounds with bounds & immutable soundLabel", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = alice.doc(`users/${ALICE_UID}/weak_sounds/short_i`);

  await assertSucceeds(ref.set(validWeakSound(ALICE_UID)));
  await assertSucceeds(
    alice
      .collection(`users/${ALICE_UID}/weak_sounds`)
      .orderBy("hitCount", "desc")
      .limit(10)
      .get()
  );

  // Valid hitCount update
  await assertSucceeds(
    ref.update({
      hitCount: 3,
      lastTip: "Keep vowel shorter.",
      exampleWord: "bit",
      updatedMs: Date.now() - 500,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject negative hitCount
  await assertFails(
    ref.update({
      hitCount: -1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject changing immutable soundLabel
  await assertFails(
    ref.update({
      soundLabel: "Changed",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Top-level catch-all denies arbitrary paths", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(alice.doc("public/config").get());
  await assertFails(alice.doc("public/config").set({ flag: true }));
});
