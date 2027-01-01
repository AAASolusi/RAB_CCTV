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

function sampleProject(uid) {
  const now = new Date(Date.now() - 5000);
  return {
    userId: uid,
    title: "CCTV Rumah Bpk Andi",
    clientName: "Bpk Andi Wijaya",
    clientPhone: "08123456789",
    location: "Jakarta Selatan",
    buildingType: "Rumah",
    status: "ACTIVE",
    brand: "Dahua",
    cameraCount: 4,
    cableMeters: 100,
    hddTerabytes: 1,
    dvrChannel: 4,
    powerSupplyAmpere: 10,
    equipmentCost: 4800000,
    materialCost: 2650000,
    serviceCost: 1300000,
    totalCost: 8750000,
    coveragePercent: 98,
    notes: "Instalasi indoor dan outdoor",
    cameraMarkers: ["0.18,0.16,45,Dome", "0.82,0.16,135,Dome"],
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("projects").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("projects").doc("p1").set(sampleProject(ALICE_UID)));
});

test("Owner can create, list, update, and delete projects with valid payload", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("projects");
  await assertSucceeds(col.get()); // Empty list succeeds
  await assertSucceeds(col.doc("p1").set(sampleProject(ALICE_UID)));
  await assertSucceeds(col.get());
  await assertSucceeds(
    col.doc("p1").update({
      title: "CCTV Rumah Bpk Andi (Revisi)",
      cameraCount: 6,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Reject future timestamp
  await assertFails(
    col.doc("p1").update({
      updatedAt: new Date(Date.now() + 60000),
    })
  );
  // Reject immutable createdAt mutation
  await assertFails(
    col.doc("p1").update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Reject extra ghost field (id)
  const withId = { ...sampleProject(ALICE_UID), id: "p2" };
  await assertFails(col.doc("p2").set(withId));
  await assertSucceeds(col.doc("p1").delete());
});

test("Cross-user access is strictly denied across all subcollections", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const bobDb = ctx.firestore();
    await bobDb.collection("users").doc(BOB_UID).collection("projects").doc("bp1").set(sampleProject(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("projects").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("projects").doc("bp1").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("projects").doc("bp1").update({ title: "Hacked" }));
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("projects").doc("bp1").delete());
});

test("Profile, catalog_items, technicians, and notifications enforce schema", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Teknisi Andi",
      companyName: "Andi Security CCTV",
      phone: "081299998888",
      email: "andi@example.com",
      defaultMarginPercent: 20,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("catalog_items").doc("c1").set({
      userId: ALICE_UID,
      name: "Kamera Dome 2MP",
      brand: "Dahua",
      category: "Kamera",
      spec: "Full HD 1080p IR 20m",
      unit: "Unit",
      unitPrice: 385000,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("catalog_items").doc("c2").set({
      userId: ALICE_UID,
      name: "Bad Category",
      brand: "Dahua",
      category: "INVALID_CAT",
      unit: "Unit",
      unitPrice: 100000,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("technicians").doc("t1").set({
      userId: ALICE_UID,
      name: "Rizky Pratama",
      role: "Teknisi Senior",
      phone: "08571234567",
      activeProjectTitle: "CCTV Rumah Bpk Andi",
      warrantyMonths: 12,
      status: "BERTUGAS",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("n1").set({
      userId: ALICE_UID,
      title: "RAB Siap",
      message: "Estimasi proyek siap dikirim ke pelanggan.",
      category: "RAB",
      unread: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("n1").update({
      unread: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
