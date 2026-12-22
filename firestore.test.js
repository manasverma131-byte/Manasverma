const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_uid_001";
const ADMIN_EMAIL = "manasverma131@gmail.com";
const ALICE_UID = "member_alice_123";
const BOB_UID = "member_bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminContext() {
  return testEnv.authenticatedContext("spoof_uid_999", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

function memberContext(uid, email = "member@example.com") {
  return testEnv.authenticatedContext(uid, {
    email,
    email_verified: true,
  });
}

function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

function sampleMemberPayload(ownerUid, overrides = {}) {
  const ts = pastDate(10000);
  return {
    ownerUid,
    fullName: "Aarav Sharma",
    email: "aarav@example.com",
    phone: "9876543210",
    gender: "Male",
    age: 26,
    heightCm: 176.5,
    weightKg: 78.2,
    fitnessGoal: "Lean Muscle Gain",
    emergencyContact: "9876543211",
    membershipStatus: "PENDING",
    totalFeesPaidInr: 0,
    pendingFeeInr: 0,
    createdAt: ts,
    updatedAt: ts,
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

test("Unauthenticated users are denied across all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("plans").get());
  await assertFails(db.collection("members").get());
  await assertFails(db.collection("payments").get());
  await assertFails(db.collection("attendance").get());
  await assertFails(db.collection("workouts").get());
  await assertFails(db.collection("diets").get());
  await assertFails(db.collection("progress_logs").get());
});

test("Email spoofing with unverified admin email is strictly rejected", async () => {
  const spoofDb = spoofedAdminContext().firestore();
  const ts = pastDate();
  await assertFails(
    spoofDb.collection("plans").doc("plan_1m").set({
      name: "Fake Plan",
      durationMonths: 1,
      priceInr: 1500,
      features: ["Gym Access"],
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(spoofDb.collection("members").get());
});

test("Users cannot escalate their own role to ADMIN", async () => {
  const aliceDb = memberContext(ALICE_UID, "alice@example.com").firestore();
  const ts = pastDate();

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      role: "ADMIN",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      role: "MEMBER",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: pastDate(1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Verma",
      updatedAt: pastDate(1000),
    })
  );
});

test("Admin manages INR membership plans; members can only read", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = memberContext(ALICE_UID).firestore();
  const ts = pastDate();

  await assertSucceeds(
    adminDb.collection("plans").doc("plan_3m").set({
      name: "Gold Quarterly",
      durationMonths: 3,
      priceInr: 4000,
      features: ["Strength Zone", "Cardio Arena", "Diet Guidance"],
      badge: "Popular",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("plans").get());
  await assertFails(
    aliceDb.collection("plans").doc("plan_1m").set({
      name: "Hack Plan",
      durationMonths: 1,
      priceInr: 1,
      features: ["Free"],
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Invalid duration rejected even for admin
  await assertFails(
    adminDb.collection("plans").doc("plan_2m").set({
      name: "Bad Plan",
      durationMonths: 2,
      priceInr: 2000,
      features: ["Access"],
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Member registration, permitted profile updates, and cross-user isolation", async () => {
  const aliceDb = memberContext(ALICE_UID, "alice@example.com").firestore();
  const bobDb = memberContext(BOB_UID, "bob@example.com").firestore();
  const adminDb = adminContext().firestore();

  // Member cannot self-activate as ACTIVE or pre-credit fees
  await assertFails(
    aliceDb.collection("members").doc(ALICE_UID).set(
      sampleMemberPayload(ALICE_UID, { membershipStatus: "ACTIVE" })
    )
  );
  await assertFails(
    aliceDb.collection("members").doc(ALICE_UID).set(
      sampleMemberPayload(ALICE_UID, { totalFeesPaidInr: 5000 })
    )
  );

  // Shadow extra 'id' field rejected
  await assertFails(
    aliceDb.collection("members").doc(ALICE_UID).set(
      sampleMemberPayload(ALICE_UID, { id: ALICE_UID })
    )
  );

  // Valid member registration succeeds
  await assertSucceeds(
    aliceDb.collection("members").doc(ALICE_UID).set(sampleMemberPayload(ALICE_UID))
  );

  // Permitted profile update succeeds
  await assertSucceeds(
    aliceDb.collection("members").doc(ALICE_UID).update({
      phone: "9988776655",
      weightKg: 76.5,
      fitnessGoal: "Fat Loss",
      updatedAt: pastDate(1000),
    })
  );

  // Restricted fields rejected for member
  await assertFails(
    aliceDb.collection("members").doc(ALICE_UID).update({
      membershipStatus: "ACTIVE",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    aliceDb.collection("members").doc(ALICE_UID).update({
      pendingFeeInr: 0,
      totalFeesPaidInr: 9999,
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user read/update/unfiltered list rejected
  await assertFails(bobDb.collection("members").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("members").get());
  await assertSucceeds(
    aliceDb.collection("members").where("ownerUid", "==", ALICE_UID).get()
  );

  // Admin can list all and activate membership
  await assertSucceeds(adminDb.collection("members").get());
  await assertSucceeds(
    adminDb.collection("members").doc(ALICE_UID).update({
      membershipStatus: "ACTIVE",
      planId: "plan_3m",
      planName: "Gold Quarterly",
      startDateEpochMs: Date.now() - 86400000,
      expiryDateEpochMs: Date.now() + 86400000 * 90,
      totalFeesPaidInr: 4000,
      pendingFeeInr: 0,
      updatedAt: pastDate(500),
    })
  );
});

test("Payments and attendance are admin-managed and owner-readable only", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = memberContext(ALICE_UID).firestore();
  const bobDb = memberContext(BOB_UID).firestore();
  const ts = pastDate();

  await assertSucceeds(
    adminDb.collection("payments").doc("pay_1").set({
      memberId: ALICE_UID,
      ownerUid: ALICE_UID,
      memberName: "Aarav Sharma",
      planId: "plan_3m",
      planName: "Gold Quarterly",
      amountInr: 4000,
      paymentMethod: "UPI",
      status: "PAID",
      referenceNo: "UPI123456",
      notes: "Paid at desk",
      paidDateEpochMs: Date.now() - 1000,
      createdByUid: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("payments").where("ownerUid", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("payments").get());
  await assertFails(bobDb.collection("payments").doc("pay_1").get());
  await assertFails(
    aliceDb.collection("payments").doc("pay_fake").set({
      memberId: ALICE_UID,
      ownerUid: ALICE_UID,
      memberName: "Aarav Sharma",
      planName: "Gold Quarterly",
      amountInr: 1,
      paymentMethod: "UPI",
      status: "PAID",
      paidDateEpochMs: Date.now() - 1000,
      createdByUid: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    adminDb.collection("attendance").doc("att_1").set({
      memberId: ALICE_UID,
      ownerUid: ALICE_UID,
      memberName: "Aarav Sharma",
      dateKey: "2026-12-21",
      checkInEpochMs: Date.now() - 1000,
      status: "PRESENT",
      markedByUid: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("attendance").where("ownerUid", "==", ALICE_UID).get()
  );
  await assertFails(bobDb.collection("attendance").doc("att_1").get());
  await assertFails(
    aliceDb.collection("attendance").doc("att_self").set({
      memberId: ALICE_UID,
      ownerUid: ALICE_UID,
      memberName: "Aarav Sharma",
      dateKey: "2026-12-21",
      checkInEpochMs: Date.now() - 1000,
      status: "PRESENT",
      markedByUid: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Workouts and diets support assigned member and ALL scopes safely", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = memberContext(ALICE_UID).firestore();
  const bobDb = memberContext(BOB_UID).firestore();
  const ts = pastDate();

  await assertSucceeds(
    adminDb.collection("workouts").doc("wk_alice").set({
      memberId: ALICE_UID,
      ownerUid: ALICE_UID,
      memberName: "Aarav Sharma",
      title: "Push Pull Legs",
      focusArea: "Hypertrophy",
      difficulty: "Intermediate",
      scheduleDays: "Mon - Sat",
      exercises: ["Bench Press 4x10", "Deadlift 4x6", "Squats 4x8"],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    adminDb.collection("workouts").doc("wk_all").set({
      ownerUid: "ALL",
      title: "Full Body Foundation",
      focusArea: "General Fitness",
      difficulty: "Beginner",
      scheduleDays: "Mon, Wed, Fri",
      exercises: ["Goblet Squat 3x12", "Push-ups 3x12"],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Exact Kotlin query: whereIn("ownerUid", listOf(uid, "ALL"))
  await assertSucceeds(
    aliceDb.collection("workouts").where("ownerUid", "in", [ALICE_UID, "ALL"]).get()
  );
  await assertFails(bobDb.collection("workouts").doc("wk_alice").get());
  await assertSucceeds(bobDb.collection("workouts").doc("wk_all").get());

  await assertSucceeds(
    adminDb.collection("diets").doc("dt_alice").set({
      memberId: ALICE_UID,
      ownerUid: ALICE_UID,
      memberName: "Aarav Sharma",
      title: "High Protein Cut",
      goal: "Fat Loss",
      caloriesTarget: 2100,
      proteinGrams: 160,
      carbsGrams: 190,
      fatGrams: 65,
      meals: ["Breakfast: Oats + Eggs", "Lunch: Paneer/Chicken Rice", "Dinner: Grilled Protein + Salad"],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("diets").where("ownerUid", "in", [ALICE_UID, "ALL"]).get()
  );
  await assertFails(bobDb.collection("diets").doc("dt_alice").get());
});

test("Progress logs allow member self-tracking and reject future timestamps", async () => {
  const aliceDb = memberContext(ALICE_UID).firestore();
  const bobDb = memberContext(BOB_UID).firestore();
  const ts = pastDate();

  await assertSucceeds(
    aliceDb.collection("progress_logs").doc("log_1").set({
      memberId: ALICE_UID,
      ownerUid: ALICE_UID,
      memberName: "Aarav Sharma",
      dateKey: "2026-12-21",
      weightKg: 77.4,
      bodyFatPct: 17.5,
      chestCm: 99.0,
      waistCm: 82.0,
      bicepCm: 36.5,
      notes: "Feeling stronger",
      recordedByUid: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("progress_logs").where("ownerUid", "==", ALICE_UID).get()
  );
  await assertFails(bobDb.collection("progress_logs").doc("log_1").get());
  await assertFails(
    aliceDb.collection("progress_logs").doc("log_future").set({
      memberId: ALICE_UID,
      ownerUid: ALICE_UID,
      memberName: "Aarav Sharma",
      dateKey: "2026-12-22",
      weightKg: 77.0,
      recordedByUid: ALICE_UID,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});
