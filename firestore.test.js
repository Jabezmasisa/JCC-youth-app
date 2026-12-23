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
const ADMIN_UID = "admin_789";
const ADMIN_EMAIL = "jabezpeter23@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

function validYouthPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 5000);
  return {
    userId: uid,
    fullName: "Grace Johnson",
    email: "grace@example.com",
    phone: "+1 555-234-5678",
    ageGroup: "18-22",
    ministry: "Worship",
    status: "active",
    notes: "Excited to join choir",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validVisitorPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 5000);
  return {
    registeredByUid: uid,
    fullName: "Daniel Carter",
    email: "daniel@example.com",
    phone: "+1 555-987-6543",
    invitedBy: "Grace Johnson",
    visitNote: "Looking for small group info",
    firstTime: true,
    followUpStatus: "new",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

// --- Unauthenticated denials ---

test("Unauthenticated user cannot read or write youth_members or visitors", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("youth_members").get());
  await assertFails(unauthDb.collection("visitors").get());
  await assertFails(
    unauthDb.collection("youth_members").doc("m1").set(validYouthPayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("visitors").doc("v1").set(validVisitorPayload(ALICE_UID))
  );
});

// --- Youth member ownership & validation ---

test("Owner can create, read, list filtered, update allowed fields, and delete own youth record", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    aliceDb.collection("youth_members").doc("m1").set(validYouthPayload(ALICE_UID))
  );
  await assertSucceeds(aliceDb.collection("youth_members").doc("m1").get());
  await assertSucceeds(
    aliceDb.collection("youth_members").where("userId", "==", ALICE_UID).get()
  );
  await assertSucceeds(
    aliceDb.collection("youth_members").doc("m1").update({
      fullName: "Grace M. Johnson",
      notes: "Updated interest",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Unfiltered query must fail for non-admin
  await assertFails(aliceDb.collection("youth_members").get());
  // Non-admin cannot change status directly
  await assertFails(
    aliceDb.collection("youth_members").doc("m1").update({
      status: "inactive",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Delete succeeds for owner
  await assertSucceeds(aliceDb.collection("youth_members").doc("m1").delete());
});

test("Reject invalid youth payloads: id field, spoofed userId, future timestamp, bad email, ghost field", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertFails(
    aliceDb.collection("youth_members").doc("m_id").set({
      id: "m_id",
      ...validYouthPayload(ALICE_UID),
    })
  );
  await assertFails(
    aliceDb.collection("youth_members").doc("m_spoof").set(validYouthPayload(BOB_UID))
  );
  await assertFails(
    aliceDb.collection("youth_members").doc("m_future").set(
      validYouthPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );
  await assertFails(
    aliceDb.collection("youth_members").doc("m_email").set(
      validYouthPayload(ALICE_UID, { email: "not-an-email" })
    )
  );
  await assertFails(
    aliceDb.collection("youth_members").doc("m_ghost").set(
      validYouthPayload(ALICE_UID, { isAdmin: true })
    )
  );
  await assertFails(
    aliceDb.collection("youth_members").doc("m_status").set(
      validYouthPayload(ALICE_UID, { status: "inactive" })
    )
  );
});

// --- Cross-user PII isolation ---

test("Cross-user cannot read, update, or delete another user's youth or visitor records", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("youth_members").doc("bob_m").set(validYouthPayload(BOB_UID));
    await db.collection("visitors").doc("bob_v").set(validVisitorPayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("youth_members").doc("bob_m").get());
  await assertFails(aliceDb.collection("youth_members").doc("bob_m").update({ fullName: "Hijacked", updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(aliceDb.collection("youth_members").doc("bob_m").delete());

  await assertFails(aliceDb.collection("visitors").doc("bob_v").get());
  await assertFails(aliceDb.collection("visitors").doc("bob_v").update({ fullName: "Hijacked", updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(aliceDb.collection("visitors").doc("bob_v").delete());
});

// --- Visitor ownership & validation ---

test("Owner can register visitor, query own visitors, update details, and cannot modify followUpStatus", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("visitors").doc("v1").set(validVisitorPayload(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("visitors").where("registeredByUid", "==", ALICE_UID).get()
  );
  await assertSucceeds(
    aliceDb.collection("visitors").doc("v1").update({
      visitNote: "Needs ride home",
      firstTime: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("visitors").doc("v1").update({
      followUpStatus: "contacted",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(aliceDb.collection("visitors").get());
});

// --- Admin & Email Spoofing tests ---

test("Unverified email matching admin cannot bypass security rules", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("youth_members").doc("bob_m").set(validYouthPayload(BOB_UID));
    await db.collection("visitors").doc("bob_v").set(validVisitorPayload(BOB_UID));
  });

  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(spoofDb.collection("youth_members").get());
  await assertFails(spoofDb.collection("visitors").get());
  await assertFails(spoofDb.collection("youth_members").doc("bob_m").get());
  await assertFails(spoofDb.collection("visitors").doc("bob_v").get());
});

test("Verified bootstrapped admin can list all records, update statuses, and delete records", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("youth_members").doc("bob_m").set(validYouthPayload(BOB_UID));
    await db.collection("visitors").doc("bob_v").set(validVisitorPayload(BOB_UID));
  });

  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(adminDb.collection("youth_members").get());
  await assertSucceeds(adminDb.collection("visitors").get());
  await assertSucceeds(
    adminDb.collection("youth_members").doc("bob_m").update({
      status: "inactive",
      notes: "Moved away for college",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    adminDb.collection("visitors").doc("bob_v").update({
      followUpStatus: "connected",
      visitNote: "Joined Wednesday small group",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Immutable createdAt cannot be altered even by admin
  await assertFails(
    adminDb.collection("visitors").doc("bob_v").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(adminDb.collection("visitors").doc("bob_v").delete());
});

test("Regular user cannot escalate privileges in admins collection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("admins").doc(ALICE_UID).set({
      email: "alice@example.com",
      createdAt: new Date(Date.now() - 1000),
    })
  );
});
