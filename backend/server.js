// OPTIONAL backend: shows how a server verifies the Firebase ID Token (JWT).
// Run:  set GOOGLE_APPLICATION_CREDENTIALS=serviceAccountKey.json  (server only, never in the app)
const express = require('express');
const admin = require('firebase-admin');

admin.initializeApp({ credential: admin.credential.applicationDefault() });
const app = express();

// FR-07 / FR-08 (SRS list) & FR-12: allow only with a valid JWT
async function requireAuth(req, res, next) {
  const header = req.headers.authorization || '';
  const token = header.startsWith('Bearer ') ? header.slice(7) : null;
  if (!token) return res.status(401).json({ error: 'Missing token' });
  try {
    req.user = await admin.auth().verifyIdToken(token); // checks signature + expiry
    next();
  } catch (e) {
    res.status(401).json({ error: 'Invalid or expired token' });
  }
}

app.get('/api/profile', requireAuth, async (req, res) => {
  const snap = await admin.firestore().collection('users').doc(req.user.uid).get(); // uid comes from the verified token
  res.json(snap.data() || {});
});

app.listen(process.env.PORT || 3000, () => console.log('API running'));
