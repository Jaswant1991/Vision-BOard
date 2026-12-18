const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_2027";
const BOB_UID = "bob_2027";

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

const pastTime = () => new Date(Date.now() - 5000);
const futureTime = () => new Date(Date.now() + 60000);

test("Unauthenticated users cannot read or write any user profile or subcollection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("dreams").get());
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).collection("goals").doc("g1").set({
      userId: ALICE_UID,
      goalName: "Unauthorized",
    })
  );
});

test("User profile create, partial update, cross-user denial, and immutable createdAt", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const t0 = pastTime();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Aarav Sharma",
      preferredLanguage: "en",
      darkTheme: false,
      remindersEnabled: true,
      seededStarterData: false,
      activeYear: 2026,
      createdAt: t0,
      updatedAt: t0,
    })
  );

  // Partial update allowed fields including activeYear
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "hi",
      seededStarterData: true,
      activeYear: 2027,
      updatedAt: pastTime(),
    })
  );

  // Reject out-of-range activeYear
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      activeYear: 1999,
      updatedAt: pastTime(),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastTime(),
      updatedAt: pastTime(),
    })
  );

  // Reject invalid language
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "fr",
      updatedAt: pastTime(),
    })
  );

  // Cross-user read & write blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      fullName: "Hijacked",
      updatedAt: pastTime(),
    })
  );
});

test("Vision Board dreams: valid create/update/list, rejects @DocumentId id field and future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const t0 = pastTime();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("dreams").doc("dream_1").set({
      userId: ALICE_UID,
      title: "Dream Villa",
      category: "Dream House",
      imageUri: "preset:house",
      whyImportant: "Peaceful home for family",
      affirmation: "I build wealth with discipline.",
      targetDate: "31-12-2027",
      estimatedAmountInr: 7500000,
      priority: "High",
      status: "In Progress",
      progressPercent: 25,
      centerFocus: true,
      sortOrder: 0,
      cardTintHex: "#1E293B",
      createdAt: t0,
      updatedAt: t0,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("dreams").doc("dream_1").update({
      progressPercent: 45,
      updatedAt: pastTime(),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("dreams").get());

  // Reject extra `id` field (breaks @DocumentId)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("dreams").doc("dream_2").set({
      id: "dream_2",
      userId: ALICE_UID,
      title: "Bad ID",
      category: "Dream Car",
      imageUri: "",
      whyImportant: "",
      affirmation: "",
      targetDate: "",
      estimatedAmountInr: 0,
      priority: "Low",
      status: "Visualizing",
      progressPercent: 0,
      centerFocus: false,
      sortOrder: 1,
      cardTintHex: "",
      createdAt: t0,
      updatedAt: t0,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("dreams").doc("dream_3").set({
      userId: ALICE_UID,
      title: "Future Time",
      category: "Dream Car",
      imageUri: "",
      whyImportant: "",
      affirmation: "",
      targetDate: "",
      estimatedAmountInr: 0,
      priority: "Low",
      status: "Visualizing",
      progressPercent: 0,
      centerFocus: false,
      sortOrder: 2,
      cardTintHex: "",
      createdAt: futureTime(),
      updatedAt: futureTime(),
    })
  );

  // Cross-user list blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("dreams").get());
});

test("Goals, Actions, Habits, Routines, Finance, Affirmations, Journal, Wheel, Reviews, Manifesto parity", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const t0 = pastTime();

  // Manifesto
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("manifestos").doc("2027").set({
      userId: ALICE_UID,
      year: 2027,
      whoAmI: "Focused builder",
      personToBecome: "Disciplined leader",
      lifePurpose: "Serve and grow",
      coreValues: "Integrity, Health",
      familyVision: "Present and joyful",
      careerVision: "Senior architect",
      financialDefinition: "Debt-free freedom",
      habitsToQuit: "Late scrolling",
      habitsToBuild: "5 AM deep work",
      yearEndVision: "Peaceful & accomplished",
      manifestoText: "2027 is my year of disciplined growth.",
      createdAt: t0,
      updatedAt: t0,
    })
  );

  // SMART Goal
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("goals").doc("goal_1").set({
      userId: ALICE_UID,
      dreamId: "dream_1",
      goalName: "Save ₹3,00,000 in 2027",
      category: "Money & Financial Freedom",
      startValue: 0,
      targetValue: 300000,
      currentValue: 75000,
      unit: "INR",
      startDate: "01-01-2027",
      targetDate: "31-12-2027",
      priority: "High",
      whyMatters: "Security",
      challenges: "Impulse spending",
      resources: "Monthly SIP",
      actionPlan: "Auto-transfer 25k monthly",
      remarks: "On track",
      status: "In Progress",
      progressPercent: 25,
      createdAt: t0,
      updatedAt: t0,
    })
  );

  // Action step
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("actions").doc("act_1").set({
      userId: ALICE_UID,
      goalId: "goal_1",
      title: "Record daily expenses",
      frequency: "Daily",
      dueDate: "31-12-2027",
      priority: "High",
      completed: false,
      notes: "Log every evening",
      createdAt: t0,
      updatedAt: t0,
    })
  );

  // Habit
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("habits").doc("hab_1").set({
      userId: ALICE_UID,
      name: "Exercise 30 mins",
      category: "Health",
      targetDaysPerWeek: 6,
      completedDates: ["2027-01-01", "2027-01-02"],
      active: true,
      createdAt: t0,
      updatedAt: t0,
    })
  );

  // Daily Routine
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("routines").doc("2027-01-02").set({
      userId: ALICE_UID,
      dateKey: "2027-01-02",
      morningVisionViewed: true,
      manifestoRead: true,
      affirmationsRead: true,
      gratitudePracticed: true,
      actionCommitted: true,
      topPriorities: "1. Deep work\n2. Workout\n3. Family call",
      eveningReviewed: false,
      lessonsLearned: "",
      tomorrowPlan: "",
      completionPercent: 83,
      createdAt: t0,
      updatedAt: t0,
    })
  );

  // Finance Profile & Transaction
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("finance_profile").doc("2027").set({
      userId: ALICE_UID,
      monthlyIncomeInr: 120000,
      additionalIncomeInr: 15000,
      monthlyExpensesInr: 55000,
      emiInr: 15000,
      totalDebtInr: 300000,
      debtPaidInr: 60000,
      monthlySavingsInr: 35000,
      emergencyFundInr: 200000,
      investmentContribInr: 25000,
      annualSavingsTargetInr: 420000,
      dreamHouseBudgetInr: 7500000,
      dreamCarBudgetInr: 1500000,
      travelBudgetInr: 250000,
      createdAt: t0,
      updatedAt: t0,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("finance_transactions").doc("tx_1").set({
      userId: ALICE_UID,
      dateStr: "02-01-2027",
      monthKey: "2027-01",
      txType: "Saving",
      category: "Emergency Fund",
      amountInr: 25000,
      remarks: "January transfer",
      createdAt: t0,
      updatedAt: t0,
    })
  );

  // Affirmation
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("affirmations").doc("aff_1").set({
      userId: ALICE_UID,
      text: "मैं हर दिन अपने लक्ष्यों की दिशा में आगे बढ़ रहा हूं।",
      category: "Discipline",
      language: "hi",
      favorite: true,
      selectedToday: true,
      createdAt: t0,
      updatedAt: t0,
    })
  );

  // Gratitude Journal
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("journals").doc("2027-01-02").set({
      userId: ALICE_UID,
      dateKey: "2027-01-02",
      gratitude1: "Morning sunlight",
      gratitude2: "Family health",
      gratitude3: "Focused work",
      goodDoneToday: "Helped a colleague",
      learnedToday: "Time blocking works",
      biggestWin: "Finished milestone",
      betterTomorrow: "Sleep by 10:30 PM",
      createdAt: t0,
      updatedAt: t0,
    })
  );

  // Wheel of Life
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wheel").doc("2027-01").set({
      userId: ALICE_UID,
      monthKey: "2027-01",
      health: 7,
      family: 8,
      relationships: 7,
      career: 8,
      finance: 6,
      personalGrowth: 8,
      spirituality: 6,
      recreation: 5,
      desiredHealth: 9,
      desiredFamily: 9,
      desiredRelationships: 9,
      desiredCareer: 9,
      desiredFinance: 9,
      desiredPersonalGrowth: 9,
      desiredSpirituality: 8,
      desiredRecreation: 8,
      createdAt: t0,
      updatedAt: t0,
    })
  );

  // Reject out-of-range Wheel score (> 10)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("wheel").doc("2027-01").update({
      health: 12,
      updatedAt: pastTime(),
    })
  );

  // Monthly Review
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reviews").doc("2027-01").set({
      userId: ALICE_UID,
      monthKey: "2027-01",
      achievements: "Saved 25k and completed 20 workouts",
      goalsCompleted: "Emergency fund milestone",
      goalsMissed: "Read 2 books",
      newSkillLearned: "Kotlin Compose Canvas",
      biggestChallenge: "Evening fatigue",
      keyLearning: "Morning routines anchor the day",
      nextMonthPriorities: "1. Save 25k\n2. 22 workouts",
      savingsAmountInr: 25000,
      performanceScore: 84,
      createdAt: t0,
      updatedAt: t0,
    })
  );
});
