# 📋 GUIDELINES - WeTrain Application Context

**Ostatnia aktualizacja:** 13.07.2026  
**Wersja:** 1.0  
**Status:** Active Development

---

## ⚠️ WAŻNA NOTKA

**Wszystkie pliki tworzone przez Copilot powinny być umieszczane w folderze `Copilot`** w strukturze projektu, aby zachować porządek i separację danych.

---

## 📱 PRZEGLĄD PROJEKTU

### Nazwa
**WeTrain** - Aplikacja webowa i mobilna do znalezienia trenera personalnego i tworzenia lokalnej społeczności sportowców.

### Autor/Zespół
- Klaudia Marzec
- Jakub Cicki
- Początek projektu: Styczeń 2026

### Cel Biznesowy
Ułatwienie niedoświadczonym osobom rozpoczęcie przygody ze sportem poprzez znalezienie odpowiedniego trenera personalnego, a trenerom personalnym znalezienie klientów i zarządzanie swoim biznesem.

---

## 👥 ARCHITEKTURA UŻYTKOWNIKÓW

### Trzy Główne Role:

#### 1. **Sportowiec (CUSTOMER)**
- Szuka trenerów personalnych
- Uczestniczy w eventach/treningach
- Zapisuje się na zajęcia
- Kupuje produkty (plany treningowe, e-booki, plany diet)
- Ocenia trenerów i obiekty
- Komunikuje się przez chat wewnętrzny
- Może tworzyć prywatne eventy (lokalne treningi)
- **Baza danych:** `customer`, `users`

#### 2. **Trener Personalny (TRAINER)**
- Promuje się i szuka klientów
- Oferuje produkty (e-booki, plany treningowe/diet, usługi 1:1)
- Zarządza subskrypcjami z klientami
- Tworzy eventy treningowe
- Może mieć wersję Premium
- **Baza danych:** `trainer`, `users`, `trainer_premium`, `product`
- **Wersja Premium funkcjonalności:**
  - Prywatny kalendarz zajęć
  - Zarządzanie zapisami podopiecznych
  - Sprzedaż własnych karnetów
  - Prywatne eventy dla posiadaczy karnetów

#### 3. **Obiekt Sportowy (SPORTS_FACILITY)**
- Rejestruje swoje kariety/członkowstwa
- Promuje się na platformie
- Tworzy eventy w swoim obiekcie
- Oceniany przez użytkowników
- **Baza danych:** `sports_facility`, `users`, `membership_plan`

---

## 🎯 GŁÓWNE FUNKCJONALNOŚCI

### 1. **Wyszukiwanie i Filtrowanie Trenerów**
- Filtracja po:
  - **Lokalizacji** (mapa interaktywna)
  - **Średniej cenie**
  - **Płci**
  - **Typie aktywności** (sport)
  - **Dostępności serwisów** (indywidualne zajęcia, plany, dieta)
  - **Ratingach i opiniach**

### 2. **Mapa Interaktywna**
- Wyświetla:
  - **Niebieskie markery** = Obiekty sportowe (siłownie, hale itp.)
  - **Zielone markery** = Miejsca na trening (ulubione miejsca społeczności)
  - **Czerwone/żółte markery** = Eventy sportowe
- Filtrowanie mapy:
  - Po lokalizacji
  - Po cenie
  - Po rodzaju aktywności
- Kliknięcie na element wyświetla szczegóły

### 3. **Tworzenie i Zarządzanie Eventami**
- **Sportowcy:** Mogą tworzyć prywatne lokalne treningi (zielone markery)
- **Trenerzy/Facilities:** Mogą tworzyć publiczne eventy w swoich obiektach
- **Szczegóły eventu:**
  - Dokładny opis
  - Miejsce + mapa z zaznaczeniem
  - Godzina
  - Limit miejsc
  - Cena (opcjonalnie)
  - Rodzaj aktywności

### 4. **Zarządzanie Zapisami na Eventy**
- Użytkownicy się zapisują na eventy
- Organizator widzi listę uczestników
- Automatyczne powiadomienia
- Możliwość uiszczenia opłaty za udział

### 5. **Chat Wewnętrzny**
- Komunikacja między Sportowcami a Trenerami
- Komunikacja między Sportowcami a Facilities
- Negocjowanie szczegółów zajęć
- Powiadomienia o nowych wiadomościach

### 6. **Forum (Społeczność)**
- Użytkownicy mogą:
  - Zadawać pytania
  - Dzielić się doświadczeniami
  - Wspierać się nawzajem
  - Poradnictwo (np. "Gdzie najlepiej morsować?")
- Budowanie społeczności

### 7. **Sprzedaż Produktów**
- **Treinerzy mogą sprzedawać:**
  - E-booki
  - Plany treningowe (30-90 dni)
  - Plany diet
  - Coachingowe plany 1:1
- **Funkcjonalność:**
  - Dodawanie produktów
  - Opisanie
  - Cenowanie
  - Zarządzanie sprzedażą
  - Dostęp do zakupionych produktów

### 8. **System Opinii i Recenzji**
- Użytkownicy oceniają:
  - Trenerów personalnych (rating 1-5)
  - Obiekty sportowe (rating 1-5)
  - Eventy
- Opinie pomagają w wyborze
- Średnia ocena wyświetlana na profilach

### 9. **Wersja Premium Trenera**
- Promowanie własnych produktów (wyższe pozycjonowanie)
- Prywatny kalendarz zajęć
- Zarządzanie subskrypcjami podopiecznych
- Sprzedaż własnych karnetów
- Prywatne eventy dla posiadaczy karnetów

---

## 💳 MODEL BIZNESOWY - MONETYZACJA

### Przychody z:
1. **Promowanie kont Trenerów Personalnych**
   - Wyższe pozycjonowanie w wyszukiwarce
   - Wyświetlanie w listach
   
2. **Subskrypcja Premium Trenerów**
   - Dostęp do kalendarza
   - Zarządzanie biznesem
   - Sprzedaż karnetów

3. **Prowizje na Platformie**
   - % od sprzedaży produktów
   - % od opłat za eventy
   - % od subskrypcji podopiecznych

### Płatności:
- **Integracja:** Stripe, PayU, P24 (Payment Providers)
- **Funkcjonalności:**
  - Pełne śledzenie transakcji
  - Obliczanie payout dla trenerów
  - Pobieranie platform fee (zakładana ~10%)
  - Status płatności: PENDING, PAID, FAILED, CANCELLED, REFUNDED

---

## 🗄️ STRUKTURA BAZY DANYCH - KLUCZOWE KONCEPTY

### ENUMS (Typy Wyliczeniowe):
- `user_role`: CUSTOMER, TRAINER, SPORTS_FACILITY
- `item_type`: EVENT, PREMIUM, PRODUCT
- `payment_status`: PENDING, REQUIRES_ACTION, PAID, FAILED, CANCELLED, REFUNDED
- `subscription_status`: ACTIVE, EXPIRED, CANCELLED
- `visibility_type`: PUBLIC, SUBSCRIBERS_ONLY
- `payment_provider`: STRIPE, PAYU, P24
- `event_participation_status`: TAKE_PART, INTERESTED

### Główne Tabele:
1. **users** - Baza wszystkich użytkowników
2. **trainer** - Profil trenera (1:1 z users)
3. **customer** - Profil sportowca (1:1 z users)
4. **sports_facility** - Profil obiektu (1:1 z users)
5. **item** - Produkty, eventy, subskrypcje (polimorficzna)
6. **product** - Produkty sprzedawane przez trenerów
7. **sport_event** - Eventy sportowe
8. **premium** - Premium subskrypcje
9. **orders** - Zamówienia
10. **payment** - Szczegóły płatności
11. **order_item** - Pozycje w zamówieniach
12. **chat**, **message** - Komunikacja
13. **review** - Opinie użytkowników
14. **user_favorite** - Ulubione itemy
15. **map_object**, **map_type** - Dane geograficzne
16. **sport** - Słownik sportów
17. **user_sport**, **event_sport** - Relacje M:N

---

## 🎨 WYMAGANIA NIEFUNKCJONALNE

### UI/UX
- **Nowoczesny design** z dużo animacjami
- **Kolorystyka:** Czerwień, czarń, elementy białe (siła, motywacja, walka)
- **Dużo dopaminy** - inspirujące, motywujące
- **Responsywny** dla mobile i web

### Technologia
- **Frontend:** SPA (Single Page Application)
- **Frameworks:** Najnowsze dostępne (React, Vue, Angular)
- **Backend:** Java Spring Boot (obecna implementacja)
- **Baza danych:** PostgreSQL
- **Hosting:** Architektura skalowalna na przyszłość

### Bezpieczeństwo
- Ochrona danych użytkowników
- RODO compliance
- Bezpieczne przechowywanie haseł (bcrypt, scrypt)
- Regulamin i Privacy Policy
- Opcjonalne udostępnianie danych kontaktowych (chat w aplikacji)

### Integracje Zewnętrzne
- **Logowanie (SSO):** Facebook, iCloud, Gmail, Microsoft
- **Mapa:** Google Maps / Mapbox (dla interaktywnej mapy)
- **Płatności:** Stripe, PayU, P24 (przełączniki)
- **AI Marketing:** TikTok integration (opcjonalnie)

### SEO
- Optymalizacja dla wyszukiwarek
- Struktura URL przyjazna dla SEO
- Meta tagi
- Schema.org markupy

### Lokalizacja
- **Wersja Główna:** Polski
- **Wersja Dodatkowa:** Angielski
- Przełącznik języka w menu

---

## 📊 CURRENT DATABASE STATUS

### Data Testowe (Stan na 13.07.2026):
- ✅ 20 użytkowników (9 klientów, 7 trenerów, 4 facilities)
- ✅ 9 produktów/eventów/premium
- ✅ 7 zamówień (RAZEM: 1,531 PLN)
- ✅ 3 eventy sportowe
- ✅ 46 sportów
- ✅ System chat, opinie, ulubione
- ✅ Wszystkie relacje i foreign keys prawidłowe

### Anomalie (NAPRAWIONE):
1. ✅ **Niezgodność kwot w zamówieniach** - FIXED
   - `total_price` = suma `order_item` dla każdego orderu
   - Wszystkie sumy zweryfikowane i poprawne

### Status: ✅ GOTOWY DO DEVELOPMENT

---

## 🔄 ŚCIEŻKA UŻYTKOWNIKA

### Sportowiec
1. Rejestracja / Logowanie SSO
2. Profil + Preferencje sportów
3. Wyszukiwanie trenerów (filtrowanie, mapa)
4. Przeglądanie profilu trenera
5. Chat + Negocjacja
6. Zapis na event lub subskrypcja
7. Płatność
8. Dostęp do produktu / Uczestnictwo w evencie
9. Opinia + Rating

### Trener
1. Rejestracja / Logowanie
2. Profil + Certyfikaty + Doświadczenie
3. Dodanie produktów (e-booki, plany)
4. Tworzenie eventów
5. Obsługa czatów
6. Premium upgrade (opcjonalnie)
7. Zarządzanie kalendarzem (Premium)
8. Analiza sprzedaży
9. Payout z zarobków

### Facility
1. Rejestracja
2. Profil + Lokalizacja
3. Dodanie karnetów
4. Tworzenie eventów
5. Chat z klientami
6. Oceny i opinie

---

## 📝 NOTATKI IMPLEMENTACYJNE

### Backend (Java Spring Boot)
- JPA Repository pattern dla wszystkich encji
- Metody: findAll(), findById(), save(), deleteById()
- Custom queries dla filtrowania
- Transaction management dla płatności

### Frontend Considerations
- State management dla user session
- Real-time notifications (WebSocket dla chatu)
- Mapa interaktywna (Google Maps API)
- Image upload (AWS S3 / Cloudinary)
- Payment form handling (Stripe.js)

### API Endpoints (Przykładowe)
```
GET    /api/trainers?location=...&sport=...&maxPrice=...
GET    /api/events/map
POST   /api/events
POST   /api/chat/messages
GET    /api/user/favorites
POST   /api/orders
POST   /api/reviews
GET    /api/products/{trainerId}
```

---

## 🎯 KEY PRIORITIES

1. **Stabilność płatności** - System musi być niezawodny
2. **Mapę + Lokalizacja** - Core differentiator aplikacji
3. **Chat** - Komunikacja jest kluczowa dla konwersji
4. **Recenzje** - Zaufanie użytkowników
5. **Performance** - SPA musi być szybka
6. **Mobile-first** - Design & Development

---

## 🚀 FUTURE FEATURES (Z DOKUMENTU)

- Forum (pełna implementacja)
- AI recommendations (sugerowanie trenerów)
- Integracja fitness trackerów (Strava, Fitbit)
- Leaderboards / Challenges
- Video calls (1:1 sessions)
- Habit tracking
- Workout history
- Virtual training

---

**Wersja dokumentu:** 1.0  
**Ostatnia zmiana:** 13.07.2026  
**Odpowiedzialny:** Copilot CLI
