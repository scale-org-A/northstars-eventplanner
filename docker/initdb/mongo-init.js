// Creates DB and imports events if json provided
const dbName = (typeof process !== 'undefined' && process.env && process.env.MONGO_INITDB_DATABASE)
  ? process.env.MONGO_INITDB_DATABASE
  : 'northstars';

const dbx = db.getSiblingDB(dbName);
dbx.createCollection('events');

// If events.json is mounted, try to load
try {
  const file = cat('/docker-entrypoint-initdb.d/events.json');
  const docs = JSON.parse(file);
  if (Array.isArray(docs)) {
    dbx.events.insertMany(docs, { ordered: false });
  }
} catch (e) {
  // ignore
}
