# 🚀 PAYMENT API PROVIDERS - Porównanie & Rekomendacje

**Data:** 13.07.2026  
**Temat:** Gotowe API vs Sam Implementować  
**Dla:** WeTrain Platform (PL)

---

## 📌 QUICK ANSWER

**Masz 4 opcje:**

| # | Podejście | Effort | Cost | Control | Rekomendacja |
|---|-----------|--------|------|---------|--------------|
| **1** | Stripe | ⭐⭐ | $$ | ✅✅✅ | **🥇 BEST** |
| **2** | Shopify | ⭐ | $$$ | ⭐ | Jeśli E-commerce 100% |
| **3** | P24/PayU | ⭐⭐⭐ | $$ | ✅✅ | Backup |
| **4** | Sam | ⭐⭐⭐⭐⭐ | FREE | ✅✅✅✅ | NIE Warte |

---

## 1️⃣ STRIPE (Rekomendowany)

### Czym jest?
Platforma płatnicza obsługująca karty kredytowe, banki, portfele cyfrowe.

### Setup:
```bash
# 1. Create account
https://stripe.com/pl/start

# 2. Get API keys
# → sk_test_... (secret, backend)
# → pk_test_... (public, frontend)

# 3. Install SDK
pip install stripe              # Python
npm install stripe @stripe/react-stripe-js  # Node.js
```

### Integracja (Java Spring Boot):

```java
// pom.xml
<dependency>
    <groupId>com.stripe</groupId>
    <artifactId>stripe-java</artifactId>
    <version>22.0.0</version>
</dependency>

// PaymentController.java
@RestController
@RequestMapping("/api/payment")
public class PaymentController {
    
    @PostMapping("/create-intent")
    public ResponseEntity<?> createPaymentIntent(@RequestBody PaymentRequest req) {
        try {
            // 1. Get order from DB
            Order order = orderService.getOrder(req.getOrderId());
            
            // 2. Create Stripe Payment Intent
            Map<String, Object> params = new HashMap<>();
            params.put("amount", (long)(order.getTotalPrice() * 100)); // in cents!
            params.put("currency", "pln");
            params.put("metadata", Map.of(
                "order_id", req.getOrderId().toString(),
                "customer_id", order.getCustomerId().toString()
            ));
            
            PaymentIntent intent = PaymentIntent.create(params);
            
            // 3. Save payment record (PENDING)
            Payment payment = new Payment();
            payment.setOrderId(order.getId());
            payment.setAmount(order.getTotalPrice());
            payment.setStatus(PaymentStatus.PENDING);
            payment.setExternalSessionId(intent.getClientSecret());
            payment.setProvider(PaymentProvider.STRIPE);
            paymentRepository.save(payment);
            
            // 4. Return client secret to frontend
            return ResponseEntity.ok(Map.of(
                "clientSecret", intent.getClientSecret()
            ));
            
        } catch (StripeException e) {
            return ResponseEntity.status(400).body(Map.of(
                "error", e.getMessage()
            ));
        }
    }
}

// WebhookController.java - Stripe wysyła tutaj potwierdzenie
@PostMapping("/webhook")
public ResponseEntity<String> handleWebhook(@RequestBody String payload,
                                           @RequestHeader("Stripe-Signature") String sig) {
    Event event = null;
    try {
        // Verify webhook signature (security!)
        event = Webhook.constructEvent(payload, sig, endpointSecret);
    } catch (SignatureVerificationException e) {
        return ResponseEntity.status(400).body(null);
    }
    
    switch (event.getType()) {
        case "payment_intent.succeeded":
            PaymentIntent intent = (PaymentIntent) event.getDataObjectDeserializer()
                .getObject()
                .orElse(null);
            
            // Find payment by external session ID
            Payment payment = paymentRepository.findByExternalSessionId(
                intent.getClientSecret()
            ).orElse(null);
            
            if (payment != null) {
                // Update payment status
                payment.setStatus(PaymentStatus.PAID);
                payment.setPaidAt(LocalDateTime.now());
                
                // Calculate payout
                long platformFeeAmount = (long)(payment.getAmount() * 0.10 * 100) / 100;
                payment.setPlatformFee(platformFeeAmount);
                payment.setTrainerPayoutAmount(payment.getAmount() - platformFeeAmount);
                
                paymentRepository.save(payment);
                
                // Update order status
                Order order = orderRepository.getById(payment.getOrderId());
                order.setStatus(OrderStatus.PAID);
                orderRepository.save(order);
                
                // Send confirmation email
                emailService.sendOrderConfirmation(order);
                
                // Unlock product access (if it's a download)
                productService.unlockProductAccess(order);
            }
            break;
            
        case "payment_intent.payment_failed":
            // Similar, but set status to FAILED
            break;
    }
    
    return ResponseEntity.ok("{}");
}
```

### Frontend (React):

```jsx
import { loadStripe } from '@stripe/stripe-js';
import { Elements, CardElement, useStripe, useElements } from '@stripe/react-stripe-js';

const stripePromise = loadStripe('pk_test_...');

export function PaymentForm({ orderId }) {
  const stripe = useStripe();
  const elements = useElements();
  const [loading, setLoading] = useState(false);
  
  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    
    try {
      // 1. Get payment intent from backend
      const response = await fetch('/api/payment/create-intent', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ orderId })
      });
      
      const { clientSecret } = await response.json();
      
      // 2. Confirm payment with Stripe
      const result = await stripe.confirmCardPayment(clientSecret, {
        payment_method: {
          card: elements.getElement(CardElement),
          billing_details: {
            name: 'Jenny Rosen'
          }
        }
      });
      
      if (result.paymentIntent.status === 'succeeded') {
        alert('✅ Płatność udana!');
        // Redirect to success page
        window.location.href = '/order-success';
      } else if (result.paymentIntent.status === 'requires_action') {
        alert('Potrzebna dodatkowa weryfikacja');
      }
    } catch (error) {
      alert('❌ Błąd płatności: ' + error.message);
    } finally {
      setLoading(false);
    }
  };
  
  return (
    <form onSubmit={handleSubmit}>
      <CardElement />
      <button type="submit" disabled={!stripe || loading}>
        {loading ? 'Przetwarzanie...' : 'Zapłać'}
      </button>
    </form>
  );
}

export default function Checkout() {
  return (
    <Elements stripe={stripePromise}>
      <PaymentForm orderId={123} />
    </Elements>
  );
}
```

### Zalety Stripe:
- ✅ **Bezpieczeństwo:** PCI DSS Level 1 certified
- ✅ **Features:** 3D Secure, fraud detection, refunds, disputes
- ✅ **Internationał:** 50+ currencies, 200+ krajów
- ✅ **Split payments:** Łatwo share revenue z trenerami
- ✅ **Dokumentacja:** Najlepsza na rynku
- ✅ **Webhook:** Automatic updates
- ✅ **Testing:** Wbudowane test mode

### Koszty Stripe:
```
Transakcja: 2.9% + 0.30 PLN
Refund: FREE (wewnątrz 90 dni)
ACH Transfer: 0.80 PLN

Przykład: Order 437 PLN
Fee: 437 * 0.029 + 0.30 = 13.97 PLN
Net dla Ciebie: 437 - 13.97 = 423.03 PLN
```

### Test Cards:
```
✅ Success: 4242 4242 4242 4242
❌ Fail:    4000 0000 0000 0002
🔐 3D Sec:  4000 0025 0000 3155
```

---

## 2️⃣ P24 (PRZELEWY24) - Alternatywa dla PL

### Czym jest?
Largest Polish payment provider. Karty + Przelewy24 (online banking).

### Setup:
```bash
# 1. Register
https://easy.przelewy24.pl/

# 2. Get credentials
# → Merchant ID
# → API Key
# → POS ID
```

### Integracja (Spring Boot):

```java
@RestController
@RequestMapping("/api/payment")
public class P24Controller {
    
    @PostMapping("/p24-create")
    public ResponseEntity<?> createP24Payment(@RequestBody PaymentRequest req) {
        // P24 SDK
        Client client = new Client(merchantId, apiKey);
        
        Order order = orderService.getOrder(req.getOrderId());
        
        // Create request
        RegisterRequest request = new RegisterRequest();
        request.setSessionId(UUID.randomUUID().toString());
        request.setAmount((int)(order.getTotalPrice() * 100)); // in groszy!
        request.setCurrency("PLN");
        request.setEmail(order.getCustomer().getEmail());
        request.setMerchantId(merchantId);
        
        // Description for user
        request.setDescription("WeTrain Order #" + order.getId());
        
        // URLs
        request.setUrlReturn("https://wetrain.pl/order-return");
        request.setUrlNotify("https://api.wetrain.pl/api/payment/p24-webhook");
        
        try {
            RegisterResponse response = client.register(request);
            
            if (response.getResultCode() == 0) {
                // Success - return redirect URL
                return ResponseEntity.ok(Map.of(
                    "redirectUrl", "https://secure.przelewy24.pl/trnRequest/" 
                        + response.getToken()
                ));
            }
        } catch (P24Exception e) {
            return ResponseEntity.status(400).body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/p24-webhook")
    public ResponseEntity<String> handleP24Webhook(@RequestBody String payload) {
        // P24 sends verification
        VerificationRequest verReq = VerificationRequest.fromPayload(payload);
        
        try {
            Client client = new Client(merchantId, apiKey);
            VerificationResponse response = client.verify(verReq);
            
            if (response.getStatus() == 0) {
                // Payment successful
                Payment payment = paymentRepository.findByExternalSessionId(
                    verReq.getSessionId()
                ).orElse(null);
                
                payment.setStatus(PaymentStatus.PAID);
                payment.setPaidAt(LocalDateTime.now());
                paymentRepository.save(payment);
                
                Order order = orderRepository.getById(payment.getOrderId());
                order.setStatus(OrderStatus.PAID);
                orderRepository.save(order);
            }
        } catch (P24Exception e) {
            // Log error
        }
        
        return ResponseEntity.ok("OK");
    }
}
```

### Zalety P24:
- ✅ **Lokalny:** Best dla polskich transakcji
- ✅ **Tanio:** 1.9% + 0.49 PLN (taniej niż Stripe)
- ✅ **Popularne:** ~90% Polaków go zna
- ✅ **Metody:** Karty + Przelewy + Apple Pay

### Wady P24:
- ❌ **Brak integracji z zagranią**
- ❌ **Słaba dokumentacja** (vs Stripe)
- ❌ **Split payments:** Trudne/niemożliwe

---

## 3️⃣ PAYU - Alternatywa #2 dla PL

### Czym jest?
Duży global player, silny w Polsce.

### Zalety:
- ✅ **Local:** Popularne w PL
- ✅ **Fee:** 2.4%
- ✅ **Split:** Wspiera revenue split dla affiliate

### Wady:
- ❌ **Dokumentacja:** OK ale nie best
- ❌ **API:** Mniej features niż Stripe

---

## 4️⃣ SHOPIFY - Jeśli chcesz gotowe

### Czym jest?
Full e-commerce platform (nie tylko płatności).

### Setup:
- ✅ Create shop
- ✅ Add products (UI)
- ✅ Payment automatic
- ✅ Shipping automatic
- ✅ Analytics automatic

### Koszt:
```
Basic: $29/month
Shopify: $79/month
Advanced: $299/month

+ 2.7% + $0.30 per transaction
```

### Kiedy warto?
- ✅ Jeśli CZYSTY e-commerce (sprzedaż produktów)
- ✅ Jeśli chcesz minimum development
- ❌ Jeśli chcesz custom features (mapa, chat, social)

**Dla WeTrain:** NIE najlepiej bo Shopify to E-commerce first, a WeTrain to platform z komunią, mapą, czatem.

---

## 🎯 MATRIX PORÓWNAŃ

### Dla WeTrain Konkretnie:

| Feature | Stripe | P24 | Shopify | DIY |
|---------|--------|-----|---------|-----|
| **Karty** | ✅ | ✅ | ✅ | ❌❌❌ |
| **Przelewy24** | ❌ | ✅ | ❌ | ❌❌❌ |
| **Fee** | 2.9% | 1.9% | 2.9%+ | - |
| **Split/Revenue** | ✅✅ | Trudne | ✅ | Custom |
| **Fraud** | ✅✅ | ✅ | ✅ | ❌ |
| **3D Secure** | ✅ | ✅ | ✅ | ❌ |
| **Refunds** | ✅ | ✅ | ✅ | Custom |
| **Docs** | 🔥 | OK | Good | ❌ |
| **Learning** | Easy | Medium | Easy | Hard |
| **Time to Implement** | 2-3h | 4-5h | 1-2h | 40-80h |

---

## 🏆 MOJA REKOMENDACJA

### Primary: **STRIPE**
```
Dlaczego:
✅ Best documentation
✅ Easy implementation
✅ Split payments (perfect for trainer payouts)
✅ International (future expansion)
✅ Strong fraud detection
✅ Webhook automation
```

### Fallback: **P24**
```
Dlaczego:
✅ Niższe fee dla polskich transakcji
✅ Przelewy24 (popularne)
✅ Backup jeśli Stripe down
```

### Both Together:
```
// backend/payment.service.ts
if (provider === 'stripe') {
  return createStripeIntent(order);
} else if (provider === 'p24') {
  return createP24Request(order);
}
```

---

## 📊 KOSZTOWY SCENARIUSZ

**Założenia:**
- 1000 zamówień/miesiąc
- Średnie zamówienie: 400 PLN
- Revenue: 400,000 PLN/miesiąc

### Scenario: Stripe
```
Transakcje:    400,000 PLN
Stripe Fee:    400,000 * 2.9% + 0.30*1000 = 12,300 PLN
Net Revenue:   387,700 PLN

Trainer Payout: 387,700 * 80% = 310,160 PLN
Your Share:     387,700 * 20% = 77,540 PLN
```

### Scenario: P24
```
Transakcje:    400,000 PLN
P24 Fee:       400,000 * 1.9% + 0.49*1000 = 8,090 PLN
Net Revenue:   391,910 PLN

Trainer Payout: 391,910 * 80% = 313,528 PLN
Your Share:     391,910 * 20% = 78,382 PLN

SAVINGS: 842 PLN/miesiąc vs Stripe
```

---

## 🚀 TIMELINE IMPLEMENTACJI

### Stripe: 3 godziny
- 1. Setup account (10 min)
- 2. Backend endpoint (30 min)
- 3. Frontend form (30 min)
- 4. Webhook handler (30 min)
- 5. Testing (30 min)
- 6. Deployment (30 min)

### P24: 4-5 godzin
- (+ more complex docs)

### DIY: 40-80 godzin
- ❌ Nie warte

---

## 📝 DECYZJA

```
┌─────────────────────────┐
│  STRIPE + P24 COMBO     │
├─────────────────────────┤
│ Primary: Stripe         │ ← Karty, international
│ Secondary: P24          │ ← Przelewy24, local
│                         │
│ Implementation: 4-5h    │
│ Cost: Medium            │
│ Feature: Best           │
└─────────────────────────┘
```

---

**Przygotował:** Copilot CLI  
**Data:** 13.07.2026  
**Status:** Ready to Implement
