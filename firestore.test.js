const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_101";
const BOB_UID = "bob_student_202";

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

// --- UNAUTHENTICATED DENIAL ---

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Guest",
      targetExam: "SSC & Railway",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("enrollments").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("notes").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("quizAttempts").get()
  );
});

// --- USER PROFILE ---

test("User profile: owner create, partial update, and security bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Valid create mirroring ShikshaRepository.ensureUserProfile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aarav Sharma",
      targetExam: "SSC & Railway",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update mirroring ShikshaRepository.updateTargetExam
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      targetExam: "UPSC / PCS",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Owner can read own profile
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Cannot list all users
  await assertFails(aliceDb.collection("users").get());

  // Cross-user read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      targetExam: "Banking",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      targetExam: "Banking",
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid targetExam enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      targetExam: "InvalidExam",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      targetExam: "Banking",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

// --- COURSE ENROLLMENTS ---

test("Enrollments: owner CRUD, progress update, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const enrollRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("enrollments")
    .doc("ssc_cgl_foundation");

  // Valid create mirroring ShikshaRepository.enrollInCourse
  await assertSucceeds(
    enrollRef.set({
      userId: ALICE_UID,
      courseId: "ssc_cgl_foundation",
      completedLessonIds: [],
      bookmarkedLessonIds: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid list query mirroring ShikshaRepository.observeEnrollments
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("enrollments").get()
  );

  // Valid partial update mirroring toggleLessonCompleted / toggleLessonBookmarked
  await assertSucceeds(
    enrollRef.update({
      completedLessonIds: ["ssc_l1"],
      lastLessonId: "ssc_l1",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject mismatched courseId vs doc ID
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("enrollments")
      .doc("neet_bio_mastery")
      .set({
        userId: ALICE_UID,
        courseId: "wrong_course_id",
        completedLessonIds: [],
        bookmarkedLessonIds: [],
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject @DocumentId 'id' inside payload
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("enrollments")
      .doc("banking_po")
      .set({
        id: "banking_po",
        userId: ALICE_UID,
        courseId: "banking_po",
        completedLessonIds: [],
        bookmarkedLessonIds: [],
        createdAt: created,
        updatedAt: created,
      })
  );

  // Cross-user list and write denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("enrollments").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("enrollments")
      .doc("ssc_cgl_foundation")
      .delete()
  );

  // Owner can unenroll
  await assertSucceeds(enrollRef.delete());
});

// --- PERSONAL STUDY NOTES ---

test("Study Notes: owner CRUD, optional courseId, bounds, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const noteRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("notes")
    .doc("note_polity_01");

  // Valid create without optional courseId
  await assertSucceeds(
    noteRef.set({
      userId: ALICE_UID,
      title: "Fundamental Rights Articles 12-35",
      subject: "Polity",
      content: "Article 14: Equality before law. Article 21: Right to life and personal liberty.",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid create with optional courseId
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("notes")
      .doc("note_ssc_02")
      .set({
        userId: ALICE_UID,
        title: "Percentage Shortcuts",
        subject: "Maths",
        content: "1/8 = 12.5%, 1/6 = 16.67%, 1/7 = 14.28%",
        courseId: "ssc_cgl_foundation",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Valid list query mirroring ShikshaRepository.observeNotes
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").get()
  );

  // Valid partial update
  await assertSucceeds(
    noteRef.update({
      title: "Fundamental Rights (Part III)",
      subject: "Indian Polity",
      content: "Articles 12 to 35 cover Right to Equality, Freedom, Against Exploitation, Religion, Culture, Remedies.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject oversized title (> 120 chars)
  await assertFails(
    noteRef.update({
      title: "A".repeat(121),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject empty content
  await assertFails(
    noteRef.update({
      content: "",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject explicit null optional courseId
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("notes")
      .doc("note_null_course")
      .set({
        userId: ALICE_UID,
        title: "Test",
        subject: "GK",
        content: "Body",
        courseId: null,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Cross-user read/update/delete denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("notes").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("notes")
      .doc("note_polity_01")
      .delete()
  );

  // Owner delete succeeds
  await assertSucceeds(noteRef.delete());
});

// --- QUIZ ATTEMPTS ---

test("Quiz Attempts: owner append-only history and validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 2000);
  const attemptRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("quizAttempts")
    .doc("attempt_001");

  // Valid create mirroring ShikshaRepository.saveQuizAttempt
  await assertSucceeds(
    attemptRef.set({
      userId: ALICE_UID,
      quizId: "daily_current_affairs",
      quizTitle: "Daily Current Affairs Booster",
      category: "Current Affairs",
      score: 4,
      totalQuestions: 5,
      accuracyPercent: 80,
      createdAt: created,
    })
  );

  // Valid list query
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").get()
  );

  // Reject update (immutable history)
  await assertFails(
    attemptRef.update({
      score: 5,
      accuracyPercent: 100,
    })
  );

  // Reject impossible score > totalQuestions
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("quizAttempts")
      .doc("attempt_bad_score")
      .set({
        userId: ALICE_UID,
        quizId: "daily_current_affairs",
        quizTitle: "Daily Current Affairs Booster",
        category: "Current Affairs",
        score: 7,
        totalQuestions: 5,
        accuracyPercent: 100,
        createdAt: created,
      })
  );

  // Cross-user denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("quizAttempts").get()
  );

  // Owner delete succeeds
  await assertSucceeds(attemptRef.delete());
});
