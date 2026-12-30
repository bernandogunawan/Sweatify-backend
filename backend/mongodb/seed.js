
// Sweatify sample seed data. Run this with mongosh against your Sweatify database.
// WARNING: This script deletes every document from the 13 listed Sweatify collections
// before inserting the sample data. It does not drop the collections or their indexes.
// This is intended for development/testing. Do not run it against production data.

const sweatify = db.getSiblingDB("Sweatify");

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
  venueCilandak: ObjectId("665000000000000000000203"),
  venueBogor: ObjectId("665000000000000000000204"),
  venueDepok: ObjectId("665000000000000000000205"),
  venueBSD: ObjectId("665000000000000000000206"),
  venueBintaro: ObjectId("665000000000000000000207"),
  venueBekasi: ObjectId("665000000000000000000208"),
  venueDosPadel: ObjectId("665000000000000000000209"),

  // Courts (18 courts)
  courtBadmintonA: ObjectId("665000000000000000000301"),
  courtFutsalA: ObjectId("665000000000000000000302"),
  courtBasketballA: ObjectId("665000000000000000000303"),
  courtTennisA: ObjectId("665000000000000000000304"),
  courtPadelKemang: ObjectId("665000000000000000000305"),
  courtFootballSenayan: ObjectId("665000000000000000000306"),
  courtBadmintonBogor: ObjectId("665000000000000000000307"),
  courtFutsalBogor: ObjectId("665000000000000000000308"),
  courtBasketballDepok: ObjectId("665000000000000000000309"),
  courtFutsalDepok: ObjectId("665000000000000000000310"),
  courtPadelBSD: ObjectId("665000000000000000000311"),
  courtTennisBSD: ObjectId("665000000000000000000312"),
  courtFootballBintaro: ObjectId("665000000000000000000313"),
  courtBadmintonBekasi: ObjectId("665000000000000000000314"),
  courtFutsalBekasi: ObjectId("665000000000000000000315"),
  courtBasketballCilandak: ObjectId("665000000000000000000316"),
  courtDosPadel1: ObjectId("665000000000000000000317"),
  courtDosPadel2: ObjectId("665000000000000000000318"),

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

// Users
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
  name: "Basketball", description: "Indoor and outdoor court basketball", iconUrl: "", active: true,
  createdAt: ISODate("2026-11-01T00:00:00.000Z"), updatedAt: ISODate("2026-11-01T00:00:00.000Z")
});

insertById("sports", ids.sportTennis, {
  name: "Tennis",
  description: "Outdoor and indoor tennis court",
  iconUrl: "",
  active: true,
  createdAt: ISODate("2026-11-01T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-01T00:00:00.000Z")
});
insertById("sports", ids.sportPadel, {
  name: "Padel", description: "Fast-paced enclosed court racket sport", iconUrl: "", active: true,
  createdAt: ISODate("2026-11-01T00:00:00.000Z"), updatedAt: ISODate("2026-11-01T00:00:00.000Z")
});
insertById("sports", ids.sportFootball, {
  name: "Football", description: "Mini soccer and full-pitch football", iconUrl: "", active: true,
  createdAt: ISODate("2026-11-01T00:00:00.000Z"), updatedAt: ISODate("2026-11-01T00:00:00.000Z")
});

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


// Venues (Jabodetabek)
insertById("venues", ids.venueSenayan, {
  name: "GBK Arena Senayan",
  address: "Jl. Asia Afrika, Gelora, Tanah Abang",
  city: "Jakarta",
  description: "Multi-purpose sports venue in the Senayan complex.",
  contactPhone: "+62215550001",
  createdAt: ISODate("2026-11-02T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-02T00:00:00.000Z")
});

insertById("venues", ids.venueKemang, {
  name: "Kemang Padel & Futsal Club",
  address: "Jl. Kemang Raya No. 25, Mampang Prapatan",
  city: "Jakarta",
  description: "Modern futsal and padel facility in South Jakarta.",
  contactPhone: "+62215550002",
  createdAt: ISODate("2026-11-03T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-03T00:00:00.000Z")
});
insertById("venues", ids.venueCilandak, {
  name: "Cilandak Town Square Hoops",
  address: "Jl. TB Simatupang Kav. 17, Cilandak",
  city: "Jakarta",
  description: "Premium indoor basketball court in South Jakarta.",
  contactPhone: "+62215550003",
  createdAt: ISODate("2026-11-03T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-03T00:00:00.000Z")
});
insertById("venues", ids.venueBogor, {
  name: "GOR Pajajaran Bogor",
  address: "Jl. Pemuda No. 4, Tanah Sareal",
  city: "Bogor",
  description: "Popular sports hall for badminton and futsal in central Bogor.",
  contactPhone: "+622515550004",
  createdAt: ISODate("2026-11-04T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-04T00:00:00.000Z")
});
insertById("venues", ids.venueDepok, {
  name: "Margonda Sport Center",
  address: "Jl. Margonda Raya No. 118, Beji",
  city: "Depok",
  description: "Easily accessible indoor futsal and basketball arena in Depok.",
  contactPhone: "+62215550005",
  createdAt: ISODate("2026-11-04T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-04T00:00:00.000Z")
});
insertById("venues", ids.venueBSD, {
  name: "BSD Sport Hub",
  address: "Jl. Pahlawan Seribu, Serpong, BSD City",
  city: "Tangerang",
  description: "Contemporary padel and tennis courts in BSD City.",
  contactPhone: "+62215550006",
  createdAt: ISODate("2026-11-05T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-05T00:00:00.000Z")
});
insertById("venues", ids.venueBintaro, {
  name: "Bintaro Mini Soccer Park",
  address: "Jl. Boulevard Bintaro Jaya Sektor 7",
  city: "Tangerang",
  description: "Outdoor synthetic turf mini soccer pitch with floodlights.",
  contactPhone: "+62215550007",
  createdAt: ISODate("2026-11-05T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-05T00:00:00.000Z")
});
insertById("venues", ids.venueBekasi, {
  name: "Summarecon Arena Bekasi",
  address: "Jl. Bulevar Ahmad Yani, Marga Mulya",
  city: "Bekasi",
  description: "Clean indoor badminton and futsal courts in Bekasi.",
  contactPhone: "+62215550008",
  createdAt: ISODate("2026-11-06T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-06T00:00:00.000Z")
});
insertById("venues", ids.venueDosPadel, {
  name: "DOS Padel Andara",
  address: "Jl. Andara Raya No. 1, Pangkalan Jati Baru, Kec. Cinere",
  city: "Depok",
  description: "Private, family-friendly indoor padel club in Andara, Depok.",
  contactPhone: "+6285285994343",
  createdAt: ISODate("2026-11-06T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-06T00:00:00.000Z")
});


// Courts (18 courts across Jabodetabek)
insertById("courts", ids.courtBadmintonA, {
  venueId: ids.venueSenayan, sportId: ids.sportBadminton, name: "GBK Badminton Court A",
  description: "Indoor badminton court with BWF-grade synthetic flooring.", hourlyRate: NumberDecimal("85000.00"),
  imageUrl: "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?w=800",
  availability: "AVAILABLE",
  createdAt: ISODate("2026-11-02T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-02T00:00:00.000Z")
});

insertById("courts", ids.courtFutsalA, {
  venueId: ids.venueKemang, sportId: ids.sportFutsal, name: "Kemang Futsal Field A",
  description: "Indoor synthetic turf futsal field.", hourlyRate: NumberDecimal("250000.00"),
  imageUrl: "https://images.unsplash.com/photo-1575361204480-aadea25e6e68?w=800",
  availability: "AVAILABLE",
  createdAt: ISODate("2026-11-03T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-03T00:00:00.000Z")
});

insertById("courts", ids.courtBasketballA, {
  venueId: ids.venueSenayan, sportId: ids.sportBasketball, name: "Senayan Basketball Court 1",
  description: "Full indoor wooden-floor basketball court.", hourlyRate: NumberDecimal("175000.00"),
  imageUrl: "https://images.unsplash.com/photo-1546519638-68e109498ffc?w=800",
  availability: "AVAILABLE",
  createdAt: ISODate("2026-11-04T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-04T00:00:00.000Z")
});

insertById("courts", ids.courtTennisA, {
  venueId: ids.venueSenayan, sportId: ids.sportTennis, name: "Senayan Tennis Court A",
  description: "Outdoor hard-surface tennis court with night lighting.", hourlyRate: NumberDecimal("150000.00"),
  imageUrl: "https://images.unsplash.com/photo-1595435934249-5df7ed86e1c0?w=800",
  availability: "AVAILABLE",
  createdAt: ISODate("2026-11-05T00:00:00.000Z"),
  updatedAt: ISODate("2026-11-05T00:00:00.000Z")
});
insertById("courts", ids.courtPadelKemang, {
  venueId: ids.venueKemang, sportId: ids.sportPadel, name: "Kemang Padel Court 1",
  description: "Glass-enclosed panoramic padel court.", hourlyRate: NumberDecimal("350000.00"),
  imageUrl: "https://images.unsplash.com/photo-1554068865-24cecd4e34b8?w=800",
  availability: "AVAILABLE", createdAt: ISODate("2026-11-05T00:00:00.000Z"), updatedAt: ISODate("2026-11-05T00:00:00.000Z")
});
insertById("courts", ids.courtFootballSenayan, {
  venueId: ids.venueSenayan, sportId: ids.sportFootball, name: "Senayan Mini Soccer Pitch",
  description: "7v7 FIFA-standard synthetic grass pitch.", hourlyRate: NumberDecimal("850000.00"),
  imageUrl: "https://images.unsplash.com/photo-1529900748604-07564a03e7a6?w=800",
  availability: "AVAILABLE", createdAt: ISODate("2026-11-05T00:00:00.000Z"), updatedAt: ISODate("2026-11-05T00:00:00.000Z")
});
insertById("courts", ids.courtBasketballCilandak, {
  venueId: ids.venueCilandak, sportId: ids.sportBasketball, name: "Cilandak Indoor Hoops",
  description: "Air-conditioned indoor basketball court.", hourlyRate: NumberDecimal("220000.00"),
  imageUrl: "https://images.unsplash.com/photo-1519861531473-9200262188bf?w=800",
  availability: "AVAILABLE", createdAt: ISODate("2026-11-05T00:00:00.000Z"), updatedAt: ISODate("2026-11-05T00:00:00.000Z")
});
insertById("courts", ids.courtBadmintonBogor, {
  venueId: ids.venueBogor, sportId: ids.sportBadminton, name: "Pajajaran Badminton Court 2",
  description: "Spacious indoor court with anti-slip carpet.", hourlyRate: NumberDecimal("65000.00"),
  imageUrl: "https://images.unsplash.com/photo-1613918431703-aa50889e3be9?w=800",
  availability: "AVAILABLE", createdAt: ISODate("2026-11-06T00:00:00.000Z"), updatedAt: ISODate("2026-11-06T00:00:00.000Z")
});
insertById("courts", ids.courtFutsalBogor, {
  venueId: ids.venueBogor, sportId: ids.sportFutsal, name: "Pajajaran Futsal Arena",
  description: "Covered vinyl futsal court with locker rooms.", hourlyRate: NumberDecimal("160000.00"),
  imageUrl: "https://images.unsplash.com/photo-1518604666860-9ed391f76460?w=800",
  availability: "AVAILABLE", createdAt: ISODate("2026-11-06T00:00:00.000Z"), updatedAt: ISODate("2026-11-06T00:00:00.000Z")
});
insertById("courts", ids.courtBasketballDepok, {
  venueId: ids.venueDepok, sportId: ids.sportBasketball, name: "Margonda Basketball Hall",
  description: "Standard indoor court ideal for sparring and leagues.", hourlyRate: NumberDecimal("150000.00"),
  imageUrl: "https://images.unsplash.com/photo-1504450758481-7338eba7524a?w=800",
  availability: "AVAILABLE", createdAt: ISODate("2026-11-06T00:00:00.000Z"), updatedAt: ISODate("2026-11-06T00:00:00.000Z")
});
insertById("courts", ids.courtFutsalDepok, {
  venueId: ids.venueDepok, sportId: ids.sportFutsal, name: "Margonda Futsal Pitch B",
  description: "Interlock flooring futsal court near Margonda Station.", hourlyRate: NumberDecimal("140000.00"),
  imageUrl: "https://images.unsplash.com/photo-1574629810360-7efbbe195018?w=800",
  availability: "AVAILABLE", createdAt: ISODate("2026-11-06T00:00:00.000Z"), updatedAt: ISODate("2026-11-06T00:00:00.000Z")
});
insertById("courts", ids.courtDosPadel1, {
  venueId: ids.venueDosPadel, sportId: ids.sportPadel, name: "DOS Padel Andara Court 1",
  description: "Private, family-friendly indoor padel court.", hourlyRate: NumberDecimal("250000.00"),
  imageUrl: "https://images.unsplash.com/photo-1554068865-24cecd4e34b8?w=800",
  availability: "AVAILABLE", createdAt: ISODate("2026-11-06T00:00:00.000Z"), updatedAt: ISODate("2026-11-06T00:00:00.000Z")
});
insertById("courts", ids.courtDosPadel2, {
  venueId: ids.venueDosPadel, sportId: ids.sportPadel, name: "DOS Padel Andara Court 2",
  description: "Private, family-friendly indoor padel court.", hourlyRate: NumberDecimal("250000.00"),
  imageUrl: "https://images.unsplash.com/photo-1554068865-24cecd4e34b8?w=800",
  availability: "AVAILABLE", createdAt: ISODate("2026-11-06T00:00:00.000Z"), updatedAt: ISODate("2026-11-06T00:00:00.000Z")
});
insertById("courts", ids.courtPadelBSD, {
  venueId: ids.venueBSD, sportId: ids.sportPadel, name: "BSD Padel Center Court",
  description: "Outdoor covered padel court with pro lighting.", hourlyRate: NumberDecimal("320000.00"),
  imageUrl: "https://images.unsplash.com/photo-1554068865-24cecd4e34b8?w=800",
  availability: "AVAILABLE", createdAt: ISODate("2026-11-06T00:00:00.000Z"), updatedAt: ISODate("2026-11-06T00:00:00.000Z")
});
insertById("courts", ids.courtTennisBSD, {
  venueId: ids.venueBSD, sportId: ids.sportTennis, name: "BSD Tennis Court 1",
  description: "All-weather acrylic hard court.", hourlyRate: NumberDecimal("135000.00"),
  imageUrl: "https://images.unsplash.com/photo-1622279457486-62dcc4a431d6?w=800",
  availability: "AVAILABLE", createdAt: ISODate("2026-11-06T00:00:00.000Z"), updatedAt: ISODate("2026-11-06T00:00:00.000Z")
});
insertById("courts", ids.courtFootballBintaro, {
  venueId: ids.venueBintaro, sportId: ids.sportFootball, name: "Bintaro 7v7 Mini Soccer",
  description: "Premium synthetic pitch with stadium LED lights.", hourlyRate: NumberDecimal("700000.00"),
  imageUrl: "https://images.unsplash.com/photo-1529900748604-07564a03e7a6?w=800",
  availability: "AVAILABLE", createdAt: ISODate("2026-11-06T00:00:00.000Z"), updatedAt: ISODate("2026-11-06T00:00:00.000Z")
});
insertById("courts", ids.courtBadmintonBekasi, {
  venueId: ids.venueBekasi, sportId: ids.sportBadminton, name: "Summarecon Badminton Court 1",
  description: "Bright indoor hall with comfortable seating.", hourlyRate: NumberDecimal("75000.00"),
  imageUrl: "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?w=800",
  availability: "AVAILABLE", createdAt: ISODate("2026-11-06T00:00:00.000Z"), updatedAt: ISODate("2026-11-06T00:00:00.000Z")
});
insertById("courts", ids.courtFutsalBekasi, {
  venueId: ids.venueBekasi, sportId: ids.sportFutsal, name: "Summarecon Futsal Field 2",
  description: "Modern synthetic turf pitch with scoreboard.", hourlyRate: NumberDecimal("180000.00"),
  imageUrl: "https://images.unsplash.com/photo-1575361204480-aadea25e6e68?w=800",
  availability: "AVAILABLE", createdAt: ISODate("2026-11-06T00:00:00.000Z"), updatedAt: ISODate("2026-11-06T00:00:00.000Z")
});

// Bookings & Payments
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


// Communities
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
  communityId: ids.communityBadminton, creatorId: ids.userOrganizer, courtId: ids.courtBadmintonA,
  locationText: "GBK Arena Senayan, Badminton Court A",
  startAt: ISODate("2026-12-05T02:00:00.000Z"), endAt: ISODate("2026-12-05T04:00:00.000Z"),
  capacity: 8, fee: NumberDecimal("25000.00"), status: "OPEN",
  createdAt: ISODate("2026-11-22T04:00:00.000Z"), updatedAt: ISODate("2026-11-22T04:00:00.000Z")
});

insertById("communityEvents", ids.eventFutsal, {
  communityId: ids.communityFutsal, creatorId: ids.userOrganizer, courtId: ids.courtFutsalA,
  locationText: "Kemang Padel & Futsal Club, Field A",
  startAt: ISODate("2026-12-06T11:00:00.000Z"), endAt: ISODate("2026-12-06T12:30:00.000Z"),
  capacity: 10, fee: NumberDecimal("40000.00"), status: "OPEN",
  createdAt: ISODate("2026-11-23T04:00:00.000Z"), updatedAt: ISODate("2026-11-23T04:00:00.000Z")
});
insertById("communityEvents", ids.eventBasketball, {
  communityId: ids.communityBasketball, creatorId: ids.userOrganizer, courtId: ids.courtBasketballA,
  locationText: "GBK Arena Senayan, Basketball Court 1",
  startAt: ISODate("2026-12-19T02:00:00.000Z"), endAt: ISODate("2026-12-19T04:00:00.000Z"),
  capacity: 12, fee: NumberDecimal("30000.00"), status: "OPEN",
  createdAt: ISODate("2026-12-10T04:00:00.000Z"), updatedAt: ISODate("2026-12-10T04:00:00.000Z")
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

// Indexes
sweatify.users.createIndex({ email: 1 }, { unique: true, name: "uq_users_email" });
sweatify.users.createIndex({ playerCode: 1 }, { unique: true, sparse: true, name: "uq_users_player_code" });
sweatify.oauthAccounts.createIndex({ provider: 1, providerUserId: 1 }, { unique: true, name: "uq_oauth_provider_user" });
sweatify.sports.createIndex({ name: 1 }, { unique: true, name: "uq_sports_name" });
sweatify.userFavoriteSports.createIndex({ userId: 1, sportId: 1 }, { unique: true, name: "uq_user_favorite_sport" });
sweatify.courts.createIndex({ venueId: 1, name: 1 }, { unique: true, name: "uq_court_venue_name" });
sweatify.bookings.createIndex({ courtId: 1, bookingDate: 1, status: 1 }, { name: "ix_booking_court_date_status" });
sweatify.payments.createIndex({ bookingId: 1 }, { unique: true, name: "uq_payment_booking" });
sweatify.communities.createIndex({ sportId: 1, city: 1 }, { name: "ix_community_sport_city" });
sweatify.communityMembers.createIndex({ communityId: 1, userId: 1 }, { unique: true, name: "uq_community_member" });
sweatify.eventAttendees.createIndex({ eventId: 1, userId: 1 }, { unique: true, name: "uq_event_attendee" });

print("Sweatify seed completed. Database: " + sweatify.getName());
print("Seeded 6 sports, 9 Jabodetabek venues (including DOS Padel Andara), and 18 courts.");