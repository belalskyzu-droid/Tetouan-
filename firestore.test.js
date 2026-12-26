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
const ADMIN_EMAIL = "belalskyzuff@gmail.com";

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

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("places").where("published", "==", true).get());
  await assertFails(db.collection("reviews").where("published", "==", true).get());
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("favorites").get());
});

test("User profile isolation and favorites subcollection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set({
    userId: ALICE_UID,
    displayName: "Alice Traveler",
    email: "alice@example.com",
    preferredLanguage: "en",
    createdAt: now,
    updatedAt: now,
  }));

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).update({
    preferredLanguage: "ar",
    updatedAt: new Date(Date.now() - 500),
  }));

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({
    createdAt: new Date(Date.now() - 200),
    updatedAt: new Date(Date.now() - 200),
  }));

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("place_hassan_ii").set({
    placeId: "place_hassan_ii",
    createdAt: now,
  }));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("favorites").get());
});

test("Places: public read with published filter, admin-only writes", async () => {
  const now = new Date(Date.now() - 2000);
  const samplePlace = {
    nameAr: "ساحة الحسن الثاني",
    nameEn: "Place Hassan II",
    descriptionAr: "قلب تطوان التاريخي",
    descriptionEn: "Historic heart of Tetouan",
    category: "ATTRACTIONS",
    medina: true,
    latitude: 35.5714,
    longitude: -5.3679,
    featured: true,
    sponsoredTier: "NONE",
    verified: true,
    published: true,
    createdAt: now,
    updatedAt: now,
  };

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext(BOB_UID, { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();

  await assertFails(aliceDb.collection("places").doc("place_hassan_ii").set(samplePlace));
  await assertFails(spoofedAdminDb.collection("places").doc("place_hassan_ii").set(samplePlace));
  await assertSucceeds(adminDb.collection("places").doc("place_hassan_ii").set(samplePlace));
  await assertSucceeds(adminDb.collection("places").doc("church_nuestra_senora_victorias").set({
    ...samplePlace,
    nameAr: "كنيسة سيدة الانتصارات",
    nameEn: "Church of Our Lady of Victories",
    category: "CHURCHES",
    medina: false,
    latitude: 35.570012,
    longitude: -5.374981,
  }));
  await assertSucceeds(adminDb.collection("places").doc("shrine_sidi_saidi").set({
    ...samplePlace,
    nameAr: "ضريح وزاوية سيدي السعيدي",
    nameEn: "Sidi Saidi Mausoleum",
    category: "SHRINES",
    medina: true,
    latitude: 35.57299,
    longitude: -5.36383,
  }));
  await assertSucceeds(adminDb.collection("places").doc("beach_stehat").set({
    ...samplePlace,
    nameAr: "شاطئ ستيحات",
    nameEn: "Stehat Beach",
    category: "BEACHES",
    medina: false,
    latitude: 35.3412,
    longitude: -4.9585,
  }));
  await assertSucceeds(adminDb.collection("places").doc("atm_attijariwafa_mohammed_v").set({
    ...samplePlace,
    nameAr: "التجاري وفا بنك - شارع محمد الخامس",
    nameEn: "Attijariwafa Bank - Mohammed V Blvd",
    category: "ATMS",
    medina: false,
    latitude: 35.5706,
    longitude: -5.3774,
  }));

  await assertSucceeds(aliceDb.collection("places").where("published", "==", true).get());
  await assertFails(aliceDb.collection("places").get());
});

test("Reviews: create/update/delete own review, prevent cross-user tampering and invalid ratings", async () => {
  const now = new Date(Date.now() - 2000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const reviewId = `place_hassan_ii_${ALICE_UID}`;

  await assertFails(aliceDb.collection("reviews").doc(reviewId).set({
    placeId: "place_hassan_ii",
    userId: ALICE_UID,
    userDisplayName: "Alice",
    rating: 6,
    comment: "Invalid stars",
    published: true,
    createdAt: now,
    updatedAt: now,
  }));

  await assertSucceeds(aliceDb.collection("reviews").doc(reviewId).set({
    placeId: "place_hassan_ii",
    userId: ALICE_UID,
    userDisplayName: "Alice",
    rating: 5,
    comment: "Stunning Andalusian architecture!",
    published: true,
    createdAt: now,
    updatedAt: now,
  }));

  await assertSucceeds(bobDb.collection("reviews").where("published", "==", true).get());
  await assertFails(bobDb.collection("reviews").doc(reviewId).update({
    comment: "Hacked comment",
    updatedAt: new Date(Date.now() - 500),
  }));
  await assertSucceeds(aliceDb.collection("reviews").doc(reviewId).update({
    rating: 4,
    comment: "Updated review: lovely square especially at sunset.",
    updatedAt: new Date(Date.now() - 500),
  }));
  await assertSucceeds(aliceDb.collection("reviews").doc(reviewId).delete());
});

test("App ratings: one rating per user, valid bounds, owner/admin delete only", async () => {
  const now = new Date(Date.now() - 2000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();

  await assertFails(aliceDb.collection("app_ratings").doc(ALICE_UID).set({
    userId: ALICE_UID,
    userDisplayName: "Alice",
    rating: 0,
    createdAt: now,
    updatedAt: now,
  }));

  await assertFails(aliceDb.collection("app_ratings").doc(BOB_UID).set({
    userId: BOB_UID,
    userDisplayName: "Alice",
    rating: 5,
    createdAt: now,
    updatedAt: now,
  }));

  await assertSucceeds(aliceDb.collection("app_ratings").doc(ALICE_UID).set({
    userId: ALICE_UID,
    userDisplayName: "Alice",
    rating: 5,
    appVersion: "22.0",
    createdAt: now,
    updatedAt: now,
  }));

  await assertSucceeds(bobDb.collection("app_ratings").get());
  await assertFails(bobDb.collection("app_ratings").doc(ALICE_UID).update({
    rating: 1,
    updatedAt: new Date(Date.now() - 500),
  }));
  await assertSucceeds(aliceDb.collection("app_ratings").doc(ALICE_UID).update({
    rating: 4,
    comment: "Great Tetouan guide!",
    updatedAt: new Date(Date.now() - 500),
  }));
  await assertFails(bobDb.collection("app_ratings").doc(ALICE_UID).delete());
  await assertSucceeds(adminDb.collection("app_ratings").doc(ALICE_UID).delete());
});

test("Visitor tracking & app_stats/public: atomic increments only, no inflation", async () => {
  const now = new Date(Date.now() - 2000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();

  // Standalone stats create without creating visitor record must fail
  await assertFails(aliceDb.collection("app_stats").doc("public").set({
    totalVisits: 1,
    uniqueVisitors: 1,
    updatedAt: now,
  }));

  // First visit by Alice: batched create of visitor doc + app_stats/public
  const batch1 = aliceDb.batch();
  batch1.set(aliceDb.collection("visitors").doc(ALICE_UID), {
    userId: ALICE_UID,
    visitCount: 1,
    firstVisitAt: now,
    lastVisitAt: now,
  });
  batch1.set(aliceDb.collection("app_stats").doc("public"), {
    totalVisits: 1,
    uniqueVisitors: 1,
    updatedAt: now,
  });
  await assertSucceeds(batch1.commit());

  // List app_stats denied; get allowed
  await assertFails(aliceDb.collection("app_stats").get());
  await assertSucceeds(bobDb.collection("app_stats").doc("public").get());
  await assertFails(bobDb.collection("visitors").doc(ALICE_UID).get());
  await assertSucceeds(adminDb.collection("visitors").get());

  // Alice cannot inflate uniqueVisitors on repeat visit
  await assertFails(aliceDb.collection("app_stats").doc("public").update({
    totalVisits: 2,
    uniqueVisitors: 2,
    updatedAt: new Date(Date.now() - 500),
  }));

  // Alice cannot jump totalVisits by +5
  await assertFails(aliceDb.collection("app_stats").doc("public").update({
    totalVisits: 6,
    uniqueVisitors: 1,
    updatedAt: new Date(Date.now() - 500),
  }));

  // Repeat visit by Alice: visitCount + 1, totalVisits + 1, uniqueVisitors unchanged
  const batch2 = aliceDb.batch();
  batch2.update(aliceDb.collection("visitors").doc(ALICE_UID), {
    visitCount: 2,
    lastVisitAt: new Date(Date.now() - 500),
  });
  batch2.update(aliceDb.collection("app_stats").doc("public"), {
    totalVisits: 2,
    uniqueVisitors: 1,
    updatedAt: new Date(Date.now() - 500),
  });
  await assertSucceeds(batch2.commit());

  // First visit by Bob: creates visitor doc + increments both totalVisits and uniqueVisitors
  const batch3 = bobDb.batch();
  batch3.set(bobDb.collection("visitors").doc(BOB_UID), {
    userId: BOB_UID,
    visitCount: 1,
    firstVisitAt: new Date(Date.now() - 400),
    lastVisitAt: new Date(Date.now() - 400),
  });
  batch3.update(bobDb.collection("app_stats").doc("public"), {
    totalVisits: 3,
    uniqueVisitors: 2,
    updatedAt: new Date(Date.now() - 400),
  });
  await assertSucceeds(batch3.commit());
});

