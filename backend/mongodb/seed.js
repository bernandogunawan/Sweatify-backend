
// Sweatify sample seed data. Run this with mongosh against your Sweatify database.
// WARNING: This script deletes every document from the 13 listed Sweatify collections
// before inserting the sample data. It does not drop the collections or their indexes.
// This is intended for development/testing. Do not run it against production data.

const sweatify = db.getSiblingDB("Sweatify");

// Clear all existing documents from every collection managed by this data layer.
// Delete dependants first for readability; MongoDB does not enforce foreign keys.
const collectionsToReset = [
  "eventAttendees",
  "communityEvents",
  "communityMembers",
  "payments",
  "bookings",
  "userFavoriteSports",
  "oauthAccounts",
  "contactMessages",
  "communities",
  "courts",
  "venues",
  "sports",
  "users"
];

print("Resetting existing Sweatify sample data...");

for (const collectionName of collectionsToReset) {
  const result = sweatify.getCollection(collectionName).deleteMany({});
  print("  " + collectionName + ": removed " + result.deletedCount + " document(s)");
}

print("Existing documents cleared. Inserting fresh sample data...");

// --------------------------------------------------
// IDS
// --------------------------------------------------

const ids = {
  // Users
  userPlayer: ObjectId("665000000000000000000001"),
  userOrganizer: ObjectId("665000000000000000000002"),

  // Sports
  sportBadminton: ObjectId("665000000000000000000101"),
  sportFutsal: ObjectId("665000000000000000000102"),
  sportBasketball: ObjectId("665000000000000000000103"),
  sportTennis: ObjectId("665000000000000000000104"),
  sportPadel: ObjectId("665000000000000000000105"),
  sportFootball: ObjectId("665000000000000000000106"),

  // Venues
  venueSenayan: ObjectId("665000000000000000000201"),
  venueKemang: ObjectId("665000000000000000000202"),

  // Courts
  courtBadmintonA: ObjectId("665000000000000000000301"),
  courtFutsalA: ObjectId("665000000000000000000302"),
  courtBasketballA: ObjectId("665000000000000000000303"),
  courtTennisA: ObjectId("665000000000000000000304"),
  courtPadelA: ObjectId("665000000000000000000305"),
  courtFootballA: ObjectId("665000000000000000000306"),

  // Bookings
  bookingConfirmed: ObjectId("665000000000000000000401"),
  bookingPending: ObjectId("665000000000000000000402"),

  // Payments
  paymentPaid: ObjectId("665000000000000000000501"),

  // Communities
  communityBadminton: ObjectId("665000000000000000000601"),
  communityFutsal: ObjectId("665000000000000000000602"),
  communityBasketball: ObjectId("665000000000000000000603"),
  communityPadel: ObjectId("665000000000000000000604"),
  communityFootball: ObjectId("665000000000000000000605"),
  communityTennis: ObjectId("665000000000000000000606"),

  // Community events
  eventBadminton: ObjectId("665000000000000000000701"),
  eventFutsal: ObjectId("665000000000000000000702"),
  eventBasketball: ObjectId("665000000000000000000703")
};

// Helper function for inserting documents with custom IDs.
function insertById(collectionName, id, fields) {
  sweatify.getCollection(collectionName).insertOne({
    _id: id,
    ...fields
  });
}

// --------------------------------------------------
// USERS
// --------------------------------------------------

insertById("users", ids.userPlayer, {
  playerCode: "SWF-0001",
  firstName: "Alya",
  lastName: "Putri",
  email: "alya@example.com",
  phone: "+628111111111",
  passwordHash: null,
  homeCity: "Jakarta",
  tagline: "Looking for badminton games",
  aboutMe: "Enjoys casual badminton and meeting new players.",
  role: "PLAYER",
  createdAt: ISODate("2026-11-20T03:00:00.000Z"),
  updatedAt: ISODate("2026-11-20T03:00:00.000Z")
});

insertById("users", ids.userOrganizer, {
  playerCode: "SWF-0002",
  firstName: "Raka",
  lastName: "Pratama",
  email: "raka@example.com",
  phone: "+628122222222",
  passwordHash: null,
  homeCity: "Jakarta",
  tagline: "Community organizer",
  aboutMe: "Organizes friendly sports sessions around Jakarta.",
  role: "PLAYER",
  createdAt: ISODate("2026-11-19T03:00:00.000Z"),
  updatedAt: ISODate("2026-11-19T03:00:00.000Z")
});

// --------------------------------------------------
// OAUTH ACCOUNTS
// --------------------------------------------------

insertById("oauthAccounts", ObjectId("665000000000000000000011"), {
  userId: ids.userPlayer,
  provider: "GOOGLE",
  providerUserId: "google-demo-user-alya-001",
  email: "alya@example.com",
  createdAt: ISODate("2026-11-20T03:00:00.000Z")
});

// --------------------------------------------------
// SPORTS
// --------------------------------------------------

insertById("sports", ids.sportBadminton, {
  name: "Badminton",
  description: "Indoor racket sport",
  iconUrl: "",
  active: true,
  createdAt: ISODate("2026-11-01T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-01T00:00:00.000Z")
});

insertById("sports", ids.sportFutsal, {
  name: "Futsal",
  description: "Small-sided indoor football",
  iconUrl: "",
  active: true,
  createdAt: ISODate("2026-11-01T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-01T00:00:00.000Z")
});

insertById("sports", ids.sportBasketball, {
  name: "Basketball",
  description: "Indoor court basketball",
  iconUrl: "",
  active: true,
  createdAt: ISODate("2026-11-01T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-01T00:00:00.000Z")
});

insertById("sports", ids.sportTennis, {
  name: "Tennis",
  description: "Outdoor and indoor tennis court",
  iconUrl: "",
  active: true,
  createdAt: ISODate("2026-11-01T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-01T00:00:00.000Z")
});

// NEW SPORT: PADEL
insertById("sports", ids.sportPadel, {
  name: "Padel",
  description: "Racket sport played on an enclosed court with glass walls.",
  iconUrl: "",
  active: true,
  createdAt: ISODate("2026-12-30T00:00:00.000Z"),
  updatedAt: ISODate("2026-12-30T00:00:00.000Z")
});

// NEW SPORT: FOOTBALL
insertById("sports", ids.sportFootball, {
  name: "Football",
  description: "Outdoor team sport played on a football field.",
  iconUrl: "",
  active: true,
  createdAt: ISODate("2026-12-30T00:00:00.000Z"),
  updatedAt: ISODate("2026-12-30T00:00:00.000Z")
});

// --------------------------------------------------
// USER FAVORITE SPORTS
// --------------------------------------------------

insertById("userFavoriteSports", ObjectId("665000000000000000000021"), {
  userId: ids.userPlayer,
  sportId: ids.sportBadminton,
  addedAt: ISODate("2026-11-20T03:10:00.000Z")
});

insertById("userFavoriteSports", ObjectId("665000000000000000000022"), {
  userId: ids.userPlayer,
  sportId: ids.sportBasketball,
  addedAt: ISODate("2026-11-20T03:11:00.000Z")
});

// --------------------------------------------------
// VENUES
// --------------------------------------------------

insertById("venues", ids.venueSenayan, {
  name: "Senayan Sports Hall",
  address: "Jl. Asia Afrika, Gelora",
  city: "Jakarta",
  description: "Multi-purpose sports venue in the Senayan area.",
  contactPhone: "+62215550001",
  createdAt: ISODate("2026-11-02T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-02T00:00:00.000Z")
});

insertById("venues", ids.venueKemang, {
  name: "Kemang Futsal Center",
  address: "Jl. Kemang Raya",
  city: "Jakarta",
  description: "Futsal facility with evening availability.",
  contactPhone: "+62215550002",
  createdAt: ISODate("2026-11-03T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-03T00:00:00.000Z")
});

// --------------------------------------------------
// COURTS
// --------------------------------------------------

insertById("courts", ids.courtBadmintonA, {
  venueId: ids.venueSenayan,
  sportId: ids.sportBadminton,
  name: "Badminton Court A",
  description: "Indoor badminton court with synthetic flooring.",
  hourlyRate: NumberDecimal("85000.00"),
  imageUrl: "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?w=800",
  availability: "AVAILABLE",
  createdAt: ISODate("2026-11-02T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-02T00:00:00.000Z")
});

insertById("courts", ids.courtFutsalA, {
  venueId: ids.venueKemang,
  sportId: ids.sportFutsal,
  name: "Futsal Field A",
  description: "Indoor synthetic turf field.",
  hourlyRate: NumberDecimal("250000.00"),
  imageUrl: "https://images.unsplash.com/photo-1575361204480-aadea25e6e68?w=800",
  availability: "AVAILABLE",
  createdAt: ISODate("2026-11-03T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-03T00:00:00.000Z")
});

insertById("courts", ids.courtBasketballA, {
  venueId: ids.venueSenayan,
  sportId: ids.sportBasketball,
  name: "Basketball Court 1",
  description: "Indoor basketball court.",
  hourlyRate: NumberDecimal("175000.00"),
  imageUrl: "https://images.unsplash.com/photo-1546519638-68e109498ffc?w=800",
  availability: "AVAILABLE",
  createdAt: ISODate("2026-11-04T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-04T00:00:00.000Z")
});

insertById("courts", ids.courtTennisA, {
  venueId: ids.venueSenayan,
  sportId: ids.sportTennis,
  name: "Tennis Court A",
  description: "Outdoor hard-surface tennis court with lighting.",
  hourlyRate: NumberDecimal("150000.00"),
  imageUrl: "https://images.unsplash.com/photo-1595435934249-5df7ed86e1c0?w=800",
  availability: "AVAILABLE",
  createdAt: ISODate("2026-11-05T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-05T00:00:00.000Z")
});

// NEW COURT: PADEL
insertById("courts", ids.courtPadelA, {
  venueId: ids.venueSenayan,
  sportId: ids.sportPadel,
  name: "Padel Court A",
  description: "Modern padel court with glass walls and artificial turf.",
  hourlyRate: NumberDecimal("200000.00"),
  imageUrl: "https://images.unsplash.com/photo-1612534847738-b3af9bc31f0c?w=800&auto=format&fit=crop&q=80",
  availability: "AVAILABLE",
  createdAt: ISODate("2026-12-30T00:00:00.000Z"),
  updatedAt: ISODate("2026-12-30T00:00:00.000Z")
});

// NEW COURT: FOOTBALL
insertById("courts", ids.courtFootballA, {
  venueId: ids.venueKemang,
  sportId: ids.sportFootball,
  name: "Football Field A",
  description: "Outdoor football field with artificial grass and goalposts.",
  hourlyRate: NumberDecimal("300000.00"),
  imageUrl: "https://images.unsplash.com/photo-1548221605-8ea86029eba3?w=800&auto=format&fit=crop&q=80",
  availability: "AVAILABLE",
  createdAt: ISODate("2026-12-30T00:00:00.000Z"),
  updatedAt: ISODate("2026-12-30T00:00:00.000Z")
});

// --------------------------------------------------
// BOOKINGS
// --------------------------------------------------

insertById("bookings", ids.bookingConfirmed, {
  userId: ids.userPlayer,
  courtId: ids.courtBadmintonA,
  bookingDate: "2026-12-05",
  startTime: "09:00",
  endTime: "10:00",
  durationMinutes: 60,
  totalPrice: NumberDecimal("85000.00"),
  status: "CONFIRMED",
  createdAt: ISODate("2026-11-25T03:00:00.000Z"),
  updatedAt: ISODate("2026-11-25T03:00:00.000Z")
});

insertById("bookings", ids.bookingPending, {
  userId: ids.userOrganizer,
  courtId: ids.courtFutsalA,
  bookingDate: "2026-12-06",
  startTime: "18:00",
  endTime: "19:30",
  durationMinutes: 90,
  totalPrice: NumberDecimal("375000.00"),
  status: "PENDING",
  createdAt: ISODate("2026-11-26T03:00:00.000Z"),
  updatedAt: ISODate("2026-11-26T03:00:00.000Z")
});

// --------------------------------------------------
// PAYMENTS
// --------------------------------------------------

insertById("payments", ids.paymentPaid, {
  bookingId: ids.bookingConfirmed,
  method: "QRIS",
  amount: NumberDecimal("85000.00"),
  status: "PAID",
  referenceCode: "SWF-DEMO-PAY-0001",
  paidAt: ISODate("2026-11-25T03:05:00.000Z"),
  createdAt: ISODate("2026-11-25T03:01:00.000Z"),
  updatedAt: ISODate("2026-11-25T03:05:00.000Z")
});

// --------------------------------------------------
// COMMUNITIES
// --------------------------------------------------

insertById("communities", ids.communityBadminton, {
  sportId: ids.sportBadminton,
  creatorId: ids.userOrganizer,
  name: "Jakarta Weekend Badminton",
  city: "Jakarta",
  skillLevel: "BEGINNER",
  scheduleTag: "WEEKEND",
  description: "A friendly community for weekend badminton sessions.",
  iconUrl: "",
  createdAt: ISODate("2026-11-10T04:00:00.000Z"),
  updatedAt: ISODate("2026-11-10T04:00:00.000Z")
});

insertById("communities", ids.communityFutsal, {
  sportId: ids.sportFutsal,
  creatorId: ids.userOrganizer,
  name: "Jakarta After-work Futsal",
  city: "Jakarta",
  skillLevel: "INTERMEDIATE",
  scheduleTag: "EVENING",
  description: "Futsal games for players after work or class.",
  iconUrl: "",
  createdAt: ISODate("2026-11-11T04:00:00.000Z"),
  updatedAt: ISODate("2026-11-11T04:00:00.000Z")
});

insertById("communities", ids.communityBasketball, {
  sportId: ids.sportBasketball,
  creatorId: ids.userOrganizer,
  name: "Jakarta Half-Court Hoops",
  city: "Jakarta",
  skillLevel: "BEGINNER",
  scheduleTag: "WEEKEND",
  description: "Casual weekend basketball pickup games in South Jakarta.",
  iconUrl: "",
  createdAt: ISODate("2026-12-01T04:00:00.000Z"),
  updatedAt: ISODate("2026-12-01T04:00:00.000Z")
});

// NEW COMMUNITY: PADEL
insertById("communities", ids.communityPadel, {
  sportId: ids.sportPadel,
  creatorId: ids.userOrganizer,
  name: "Jakarta Padel Community",
  city: "Jakarta",
  skillLevel: "BEGINNER",
  scheduleTag: "WEEKEND",
  description: "Meet new players, learn padel, and enjoy friendly matches around Jakarta.",
  iconUrl: "",
  createdAt: ISODate("2026-12-30T04:00:00.000Z"),
  updatedAt: ISODate("2026-12-30T04:00:00.000Z")
});

// NEW COMMUNITY: FOOTBALL
insertById("communities", ids.communityFootball, {
  sportId: ids.sportFootball,
  creatorId: ids.userOrganizer,
  name: "Jakarta Football Community",
  city: "Jakarta",
  skillLevel: "INTERMEDIATE",
  scheduleTag: "WEEKEND",
  description: "A community for football enthusiasts to organize matches and meet teammates.",
  iconUrl: "",
  createdAt: ISODate("2026-12-30T04:00:00.000Z"),
  updatedAt: ISODate("2026-12-30T04:00:00.000Z")
});

// NEW COMMUNITY: TENNIS
insertById("communities", ids.communityTennis, {
  sportId: ids.sportTennis,
  creatorId: ids.userOrganizer,
  name: "Jakarta Tennis Community",
  city: "Jakarta",
  skillLevel: "BEGINNER",
  scheduleTag: "WEEKEND",
  description: "A welcoming tennis community for beginners and casual players in Jakarta.",
  iconUrl: "",
  createdAt: ISODate("2026-12-30T04:00:00.000Z"),
  updatedAt: ISODate("2026-12-30T04:00:00.000Z")
});

// --------------------------------------------------
// COMMUNITY MEMBERS
// --------------------------------------------------

// Badminton
insertById("communityMembers", ObjectId("665000000000000000000801"), {
  communityId: ids.communityBadminton,
  userId: ids.userOrganizer,
  role: "ORGANIZER",
  agreementAt: ISODate("2026-11-10T04:00:00.000Z"),
  joinedAt: ISODate("2026-11-10T04:00:00.000Z")
});

insertById("communityMembers", ObjectId("665000000000000000000802"), {
  communityId: ids.communityBadminton,
  userId: ids.userPlayer,
  role: "MEMBER",
  agreementAt: ISODate("2026-11-20T04:00:00.000Z"),
  joinedAt: ISODate("2026-11-20T04:00:00.000Z")
});

// Futsal
insertById("communityMembers", ObjectId("665000000000000000000803"), {
  communityId: ids.communityFutsal,
  userId: ids.userOrganizer,
  role: "ORGANIZER",
  agreementAt: ISODate("2026-11-11T04:00:00.000Z"),
  joinedAt: ISODate("2026-11-11T04:00:00.000Z")
});

// Basketball
insertById("communityMembers", ObjectId("665000000000000000000804"), {
  communityId: ids.communityBasketball,
  userId: ids.userOrganizer,
  role: "ORGANIZER",
  agreementAt: ISODate("2026-12-01T04:00:00.000Z"),
  joinedAt: ISODate("2026-12-01T04:00:00.000Z")
});

insertById("communityMembers", ObjectId("665000000000000000000805"), {
  communityId: ids.communityBasketball,
  userId: ids.userPlayer,
  role: "MEMBER",
  agreementAt: ISODate("2026-12-02T04:00:00.000Z"),
  joinedAt: ISODate("2026-12-02T04:00:00.000Z")
});

// NEW: PADEL MEMBERS
insertById("communityMembers", ObjectId("665000000000000000000806"), {
  communityId: ids.communityPadel,
  userId: ids.userOrganizer,
  role: "ORGANIZER",
  agreementAt: ISODate("2026-12-30T04:00:00.000Z"),
  joinedAt: ISODate("2026-12-30T04:00:00.000Z")
});

insertById("communityMembers", ObjectId("665000000000000000000807"), {
  communityId: ids.communityPadel,
  userId: ids.userPlayer,
  role: "MEMBER",
  agreementAt: ISODate("2026-12-30T04:05:00.000Z"),
  joinedAt: ISODate("2026-12-30T04:05:00.000Z")
});

// NEW: FOOTBALL MEMBERS
insertById("communityMembers", ObjectId("665000000000000000000808"), {
  communityId: ids.communityFootball,
  userId: ids.userOrganizer,
  role: "ORGANIZER",
  agreementAt: ISODate("2026-12-30T04:00:00.000Z"),
  joinedAt: ISODate("2026-12-30T04:00:00.000Z")
});

insertById("communityMembers", ObjectId("665000000000000000000809"), {
  communityId: ids.communityFootball,
  userId: ids.userPlayer,
  role: "MEMBER",
  agreementAt: ISODate("2026-12-30T04:05:00.000Z"),
  joinedAt: ISODate("2026-12-30T04:05:00.000Z")
});

// NEW: TENNIS MEMBERS
insertById("communityMembers", ObjectId("665000000000000000000810"), {
  communityId: ids.communityTennis,
  userId: ids.userOrganizer,
  role: "ORGANIZER",
  agreementAt: ISODate("2026-12-30T04:00:00.000Z"),
  joinedAt: ISODate("2026-12-30T04:00:00.000Z")
});

insertById("communityMembers", ObjectId("665000000000000000000811"), {
  communityId: ids.communityTennis,
  userId: ids.userPlayer,
  role: "MEMBER",
  agreementAt: ISODate("2026-12-30T04:05:00.000Z"),
  joinedAt: ISODate("2026-12-30T04:05:00.000Z")
});

// --------------------------------------------------
// COMMUNITY EVENTS
// --------------------------------------------------

insertById("communityEvents", ids.eventBadminton, {
  communityId: ids.communityBadminton,
  creatorId: ids.userOrganizer,
  courtId: ids.courtBadmintonA,
  locationText: "Senayan Sports Hall, Badminton Court A",
  startAt: ISODate("2026-12-05T02:00:00.000Z"),
  endAt: ISODate("2026-12-05T04:00:00.000Z"),
  capacity: 8,
  fee: NumberDecimal("25000.00"),
  status: "OPEN",
  createdAt: ISODate("2026-11-22T04:00:00.000Z"),
  updatedAt: ISODate("2026-11-22T04:00:00.000Z")
});

insertById("communityEvents", ids.eventFutsal, {
  communityId: ids.communityFutsal,
  creatorId: ids.userOrganizer,
  courtId: ids.courtFutsalA,
  locationText: "Kemang Futsal Center, Field A",
  startAt: ISODate("2026-12-06T11:00:00.000Z"),
  endAt: ISODate("2026-12-06T12:30:00.000Z"),
  capacity: 10,
  fee: NumberDecimal("40000.00"),
  status: "OPEN",
  createdAt: ISODate("2026-11-23T04:00:00.000Z"),
  updatedAt: ISODate("2026-11-23T04:00:00.000Z")
});

// Future event scheduled for Saturday, Dec 19, 2026 (09:00-11:00 WIB / 02:00-04:00 UTC)
insertById("communityEvents", ids.eventBasketball, {
  communityId: ids.communityBasketball,
  creatorId: ids.userOrganizer,
  courtId: ids.courtBasketballA,
  locationText: "Senayan Sports Hall, Basketball Court 1",
  startAt: ISODate("2026-12-19T02:00:00.000Z"),
  endAt: ISODate("2026-12-19T04:00:00.000Z"),
  capacity: 12,
  fee: NumberDecimal("30000.00"),
  status: "OPEN",
  createdAt: ISODate("2026-12-10T04:00:00.000Z"),
  updatedAt: ISODate("2026-12-10T04:00:00.000Z")
});

// --------------------------------------------------
// EVENT ATTENDEES
// --------------------------------------------------

insertById("eventAttendees", ObjectId("665000000000000000000901"), {
  eventId: ids.eventBadminton,
  userId: ids.userOrganizer,
  status: "REGISTERED",
  registeredAt: ISODate("2026-11-22T04:10:00.000Z")
});

insertById("eventAttendees", ObjectId("665000000000000000000902"), {
  eventId: ids.eventBadminton,
  userId: ids.userPlayer,
  status: "REGISTERED",
  registeredAt: ISODate("2026-11-22T04:15:00.000Z")
});

insertById("eventAttendees", ObjectId("665000000000000000000903"), {
  eventId: ids.eventBasketball,
  userId: ids.userOrganizer,
  status: "REGISTERED",
  registeredAt: ISODate("2026-12-10T04:05:00.000Z")
});

insertById("eventAttendees", ObjectId("665000000000000000000904"), {
  eventId: ids.eventBasketball,
  userId: ids.userPlayer,
  status: "REGISTERED",
  registeredAt: ISODate("2026-12-10T04:10:00.000Z")
});

// --------------------------------------------------
// CONTACT MESSAGES
// --------------------------------------------------

insertById("contactMessages", ObjectId("665000000000000000001001"), {
  userId: ids.userPlayer,
  fullName: "Alya Putri",
  email: "alya@example.com",
  subject: "Venue information",
  message: "Could you confirm the available badminton courts?",
  createdAt: ISODate("2026-11-24T05:00:00.000Z")
});

// --------------------------------------------------
// INDEXES
// --------------------------------------------------

// Explicit indexes matching the annotations in the Java document classes.

sweatify.users.createIndex(
  { email: 1 },
  { unique: true, name: "uq_users_email" }
);

sweatify.users.createIndex(
  { playerCode: 1 },
  { unique: true, sparse: true, name: "uq_users_player_code" }
);

sweatify.oauthAccounts.createIndex(
  { provider: 1, providerUserId: 1 },
  { unique: true, name: "uq_oauth_provider_user" }
);

sweatify.sports.createIndex(
  { name: 1 },
  { unique: true, name: "uq_sports_name" }
);

sweatify.userFavoriteSports.createIndex(
  { userId: 1, sportId: 1 },
  { unique: true, name: "uq_user_favorite_sport" }
);

sweatify.courts.createIndex(
  { venueId: 1, name: 1 },
  { unique: true, name: "uq_court_venue_name" }
);

sweatify.bookings.createIndex(
  { courtId: 1, bookingDate: 1, status: 1 },
  { name: "ix_booking_court_date_status" }
);

sweatify.payments.createIndex(
  { bookingId: 1 },
  { unique: true, name: "uq_payment_booking" }
);

sweatify.communities.createIndex(
  { sportId: 1, city: 1 },
  { name: "ix_community_sport_city" }
);

sweatify.communityMembers.createIndex(
  { communityId: 1, userId: 1 },
  { unique: true, name: "uq_community_member" }
);

sweatify.eventAttendees.createIndex(
  { eventId: 1, userId: 1 },
  { unique: true, name: "uq_event_attendee" }
);

// --------------------------------------------------
// COMPLETION
// --------------------------------------------------

print("Sweatify seed completed. Database: " + sweatify.getName());

print("All 13 managed collections were cleared before the fresh sample records were inserted.");

print("New sports added: Padel, Football.");
print("New courts added: Padel Court A, Football Field A.");
print("New communities added: Jakarta Padel Community, Jakarta Football Community, Jakarta Tennis Community.");

print("You can inspect the data in MongoDB Compass.");
