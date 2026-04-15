import express from 'express';
import { createServer as createViteServer } from 'vite';
import path from 'path';
import dotenv from 'dotenv';
import { v4 as uuidv4 } from 'uuid';
import axios from 'axios';
import QRCode from 'qrcode';
import crypto from 'crypto';
import pg from 'pg';

const { Pool } = pg;

dotenv.config();

const app = express();
const PORT = 3000;

app.use(express.json());

// --- Database Connection ---
const pool = new Pool({
  connectionString: process.env.DATABASE_URL,
});

// --- Middleware: API Key for POS ---
const authMiddleware = (req: express.Request, res: express.Response, next: express.NextFunction) => {
  const apiKey = req.headers['x-api-key'];
  if (apiKey !== process.env.API_KEY_POS) {
    return res.status(401).json({ error: 'Unauthorized' });
  }
  next();
};

// --- Routes ---

// 1. Create Payment
app.post('/api/payments', authMiddleware, async (req, res) => {
  const { amount, currency, method } = req.body;
  const id = uuidv4();

  let paymentLink = '';
  let qrCode = '';

  try {
    if (method === 'mobile_money' || method === 'card') {
      // Flutterwave Integration Mock
      // In production: const response = await axios.post('https://api.flutterwave.com/v3/payments', ...)
      paymentLink = `https://checkout.flutterwave.com/v3/hosted/pay/${id}`;
    } else if (method === 'crypto') {
      // Manual Crypto QR Code (Direct to Binance or Wallet)
      const cryptoAddress = 'bc1qxy2kgdygjrsqtzq2n0yrf2493p83kkfjhx0wlh'; // Mock address
      qrCode = await QRCode.toDataURL(cryptoAddress);
    }

    const newPayment = {
      id,
      amount,
      currency: currency || 'MZN',
      method,
      status: 'pending',
      payment_link: paymentLink,
      qr_code: qrCode,
      created_at: new Date()
    };

    await pool.query(
      'INSERT INTO payments (id, amount, currency, method, status, payment_link, qr_code, created_at) VALUES ($1, $2, $3, $4, $5, $6, $7, $8)',
      [newPayment.id, newPayment.amount, newPayment.currency, newPayment.method, newPayment.status, newPayment.payment_link, newPayment.qr_code, newPayment.created_at]
    );

    res.status(201).json(newPayment);
  } catch (error) {
    console.error('Payment creation error:', error);
    res.status(500).json({ error: 'Failed to create payment' });
  }
});

// 2. Get Payment Status
app.get('/api/payments/:id', authMiddleware, async (req, res) => {
  try {
    const result = await pool.query('SELECT * FROM payments WHERE id = $1', [req.params.id]);
    const payment = result.rows[0];
    if (!payment) return res.status(404).json({ error: 'Payment not found' });
    res.json(payment);
  } catch (error) {
    console.error('Error fetching payment:', error);
    res.status(500).json({ error: 'Database error' });
  }
});

// 3. Webhook: Flutterwave
app.post('/api/webhook/flutterwave', async (req, res) => {
  const secretHash = process.env.FLW_SECRET_HASH;
  const signature = req.headers['verif-hash'];

  if (!signature || signature !== secretHash) {
    return res.status(401).end();
  }

  const data = req.body;

  if (data.event === 'charge.completed' && data.data.status === 'successful') {
    const txRef = data.data.tx_ref;

    try {
      // Update payment status
      await pool.query(
        "UPDATE payments SET status='success' WHERE id=$1",
        [txRef]
      );

      console.log('Pagamento confirmado:', txRef);

      // Fetch payment details to execute trade
      const result = await pool.query('SELECT * FROM payments WHERE id = $1', [txRef]);
      const payment = result.rows[0];

      if (payment) {
        executeTrade(payment);
      }
    } catch (error) {
      console.error('Webhook processing error:', error);
    }
  }

  res.sendStatus(200);
});

// 4. Webhook: Crypto (Manual confirmation or other provider)
app.post('/api/webhook/crypto', (req, res) => {
  // Logic for manual crypto confirmation or other provider
  res.status(200).send();
});

// --- Post-Payment Action: Trading ---
async function executeTrade(payment: any) {
  console.log(`Executing trade for payment ${payment.id}...`);
  
  try {
    // Binance Integration for all successful payments
    console.log('Integrating with Binance API for trade execution...');
    
    // Update transaction record
    await pool.query(
      'INSERT INTO transactions (id, payment_id, status, created_at) VALUES ($1, $2, $3, $4)',
      [uuidv4(), payment.id, 'completed', new Date()]
    );
  } catch (error) {
    console.error('Trade execution failed:', error);
  }
}

// --- Vite Integration ---
async function startServer() {
  if (process.env.NODE_ENV !== 'production') {
    const vite = await createViteServer({
      server: { middlewareMode: true },
      appType: 'spa',
    });
    app.use(vite.middlewares);
  } else {
    const distPath = path.join(process.cwd(), 'dist');
    app.use(express.static(distPath));
    app.get('*', (req, res) => {
      res.sendFile(path.join(distPath, 'index.html'));
    });
  }

  app.listen(PORT, '0.0.0.0', () => {
    console.log(`Server running on http://localhost:${PORT}`);
  });
}

startServer();
