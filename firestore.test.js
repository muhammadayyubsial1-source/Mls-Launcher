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
const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection(`users/${ALICE_UID}/notes`).get());
  await assertFails(unauth.collection(`users/${ALICE_UID}/profile`).doc("settings").get());
  await assertFails(unauth.collection(`users/${ALICE_UID}/reminders`).get());
  await assertFails(unauth.collection(`users/${ALICE_UID}/appUsage`).get());
});

test("Owner can create, update, and list synced notes; cross-user blocked", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection(`users/${ALICE_UID}/notes`).doc("note_1").set({
      userId: ALICE_UID,
      title: "Spring Preset",
      body: "Stiffness 380, damping 0.72",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    alice.collection(`users/${ALICE_UID}/notes`).doc("note_1").update({
      title: "Updated Preset",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(alice.collection(`users/${ALICE_UID}/notes`).get());
  await assertFails(bob.collection(`users/${ALICE_UID}/notes`).doc("note_1").get());
  await assertFails(
    alice.collection(`users/${ALICE_UID}/notes`).doc("note_1").update({
      createdAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    alice.collection(`users/${ALICE_UID}/notes`).doc("bad_note").set({
      id: "bad_note",
      userId: ALICE_UID,
      title: "Ghost ID",
      body: "Should reject",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Owner profile create & partial update enforce bounds and immutability", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection(`users/${ALICE_UID}/profile`).doc("settings").set({
      userId: ALICE_UID,
      wallpaperId: "titanium",
      darkGlassMode: false,
      glassOpacity: 0.24,
      blurRadiusDp: 26,
      specularShine: 0.72,
      iconRoundness: 0.24,
      showBadges: true,
      showLabels: true,
      springPreset: "LIQUID_GLASS",
      springStiffness: 380,
      springDamping: 0.72,
      hapticsEnabled: true,
      hapticIntensity: "CRISP",
      activeFocus: "PERSONAL",
      showFloatingTabBar: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    alice.collection(`users/${ALICE_UID}/profile`).doc("settings").update({
      wallpaperId: "ocean",
      springStiffness: 420,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp or out-of-bounds stiffness
  await assertFails(
    alice.collection(`users/${ALICE_UID}/profile`).doc("settings").update({
      springStiffness: 9999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    alice.collection(`users/${ALICE_UID}/profile`).doc("settings").update({
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Reminders and appUsage enforce schema and ownership", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection(`users/${ALICE_UID}/reminders`).doc("rem_1").set({
      userId: ALICE_UID,
      title: "Enable Notification Listener",
      completed: false,
      accentTag: "blue",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    alice.collection(`users/${ALICE_UID}/appUsage`).doc("COPILOT").set({
      userId: ALICE_UID,
      appId: "COPILOT",
      launchCount: 4,
      morningCount: 2,
      afternoonCount: 1,
      eveningCount: 1,
      nightCount: 0,
      lastLaunchMs: Date.now() - 1000,
      updatedAt: now,
    })
  );

  await assertFails(
    alice.collection(`users/${ALICE_UID}/reminders`).doc("rem_bad").set({
      userId: BOB_UID,
      title: "Spoofed owner",
      completed: false,
      accentTag: "blue",
      createdAt: now,
      updatedAt: now,
    })
  );
});
