# DeepfakeDetector — Android App

Aplicație Android pentru detectarea imaginilor deepfake, cu autentificare, istoric, hartă, statistici și sfaturi educaționale.

---

## Cuprins

1. [Descriere generală](#descriere-generală)
2. [Tehnologii folosite](#tehnologii-folosite)
3. [Structura proiectului](#structura-proiectului)
4. [Funcționalități și cum funcționează](#funcționalități-și-cum-funcționează)
   - [Autentificare](#autentificare)
   - [Detectare deepfake](#detectare-deepfake)
   - [Istoric scanări](#istoric-scanări)
   - [Hartă](#hartă)
   - [Statistici](#statistici)
   - [Profil și setări](#profil-și-setări)
   - [Tips](#tips)
5. [Modele de date](#modele-de-date)
6. [Arhitectura aplicației](#arhitectura-aplicației)
7. [Permisiuni](#permisiuni)
8. [Configurare și rulare](#configurare-și-rulare)

---

## Descriere generală

**DeepfakeDetector** este o aplicație Android care permite utilizatorilor să încarce imagini, să le analizeze pentru a determina dacă sunt „REAL" sau „FAKE", să vadă istoricul scanărilor pe o hartă cu locații GPS, să urmărească statistici și să citească sfaturi despre cum să identifice deepfake-urile.

Aplicația folosește un backend cloud (Back4App/Parse) pentru stocarea datelor și autentificarea utilizatorilor, și un cache local SQLite pentru statistici.

---

## Tehnologii folosite

| Tehnologie | Utilizare |
|---|---|
| **Java** | Limbajul principal de programare |
| **Android SDK (API 24–35)** | Platforma țintă |
| **Material Design 3** | Componente UI (CardView, Button, TextInputLayout, BottomNavigationView, Switch etc.) |
| **Parse / Back4App** | Backend-as-a-Service: autentificare, stocare date în cloud, fișiere, geolocalizare |
| **Google Maps SDK** | Afișarea locațiilor scanărilor pe hartă interactivă |
| **Google Play Services Location** | Obținerea locației GPS curente la momentul scanării |
| **Glide** | Încărcarea și afișarea eficientă a imaginilor (din Parse în RecyclerView) |
| **SQLite (SQLiteOpenHelper)** | Cache local pentru statistici (fake/real count), funcționează și offline |
| **RecyclerView** | Listare scanări în istoric, avataruri în picker |
| **Fragment + BottomNavigationView** | Navigarea între secțiunile principale ale aplicației |
| **ActivityResultContracts** | Selectarea imaginilor din galerie (API modern, înlocuiește startActivityForResult) |
| **HTTP URLConnection** | Fetch de tips dintr-un endpoint JSON extern |
| **Custom View (Canvas)** | Pie chart desenat manual cu `android.graphics.Canvas` |
| **SharedPreferences** | Salvarea preferinței Dark Mode |

---

## Structura proiectului

```
app/src/main/java/.../
│
├── ParseApplication.java       # Inițializare Parse SDK și Dark Mode la startup
├── MainActivity.java           # Ecranul de login
├── SignupActivity.java         # Ecranul de înregistrare
├── HomeActivity.java           # Container principal cu BottomNav și Fragments
├── ScanDetailActivity.java     # Detalii complete ale unui scan selectat
├── TipsActivity.java           # Listă de sfaturi deepfake fetchate din API
│
├── DetectFragment.java         # Selecție imagine și analiză deepfake
├── HistoryFragment.java        # Istoricul scanărilor cu swipe-to-delete
├── MapFragment.java            # Harta cu locațiile scanărilor
├── StatsFragment.java          # Statistici globale + pie chart
├── ProfileFragment.java        # Profil utilizator + avatar picker
├── SettingsFragment.java       # Dark mode + schimbare parolă
│
├── Scan.java                   # Model ParseObject pentru o scanare
├── ScanDbHelper.java           # SQLite helper pentru cache statistici
├── ScanAdapter.java            # RecyclerView adapter pentru istoric
├── AvatarAdapter.java          # RecyclerView adapter pentru avatar picker
├── TipsAdapter.java            # ArrayAdapter pentru lista de tips
├── PieChartView.java           # Custom View pentru pie chart
```

---

## Funcționalități și cum funcționează

### Autentificare

**Fișiere:** `MainActivity.java`, `SignupActivity.java`, `ParseApplication.java`

La pornirea aplicației, `ParseApplication.onCreate()` inițializează SDK-ul Parse cu credențialele Back4App (App ID, Client Key, Server URL) și aplică tema Dark/Light salvată în `SharedPreferences`.

**Login (`MainActivity`):**
- Utilizatorul introduce email și parolă.
- Se apelează `ParseUser.logInInBackground(username, password, callback)`.
- Dacă autentificarea reușește, se lansează `HomeActivity` și `MainActivity` se închide (`finish()`).
- Dacă utilizatorul era deja logat (`ParseUser.getCurrentUser() != null`), se trece direct la `HomeActivity`.

**Signup (`SignupActivity`):**
- Se creează un obiect `ParseUser` cu username, email și parolă.
- Se apelează `user.signUpInBackground(callback)`, care creează contul în cloud.
- La succes, utilizatorul este dus direct la `HomeActivity`.

---

### Detectare deepfake

**Fișiere:** `DetectFragment.java`, `fragment_detect.xml`

Acesta este ecranul central al aplicației.

**Selecție imagine:**
- Se folosește `ActivityResultContracts.StartActivityForResult` (API modern Android) pentru a lansa galeria.
- Imaginea selectată este convertită în `Bitmap` cu `MediaStore.Images.Media.getBitmap()` și afișată în `ImageView`.

**Analiză:**
- La apăsarea butonului „Detect", se apelează `analyzeImage(bitmap)`.
- Rezultatul curent este o simulare (random „REAL" sau „FAKE" cu un scor de confidență între 85–99%) cu un delay de 1.5 secunde, pentru a simula procesarea.
- *(Structura este pregătită pentru integrarea unui model ML real — funcția `analyzeImage` poate fi înlocuită cu un apel la un API de inferență.)*

**Salvare scanare:**
- După analiză, se apelează `saveScanToHistory()`.
- Imaginea este comprimată în JPEG (70% calitate) și stocată ca `ParseFile` pe Back4App.
- Se creează un obiect `Scan` (ParseObject) cu: utilizatorul curent, rezultatul, confidența, imaginea și (opțional) locația GPS.
- Locația GPS este obținută cu `FusedLocationProviderClient` (Google Play Services Location), doar dacă permisiunea `ACCESS_FINE_LOCATION` a fost acordată.
- Scanarea este salvată în cloud cu `scan.saveInBackground()` și local (în cache Parse) cu `scan.pinInBackground(SCAN_LABEL)`.

---

### Istoric scanări

**Fișiere:** `HistoryFragment.java`, `ScanAdapter.java`, `item_scan.xml`, `ScanDetailActivity.java`

Afișează toate scanările efectuate de utilizatorul curent, ordonate descrescător după dată.

**Cum funcționează:**
- Se construiește un `ParseQuery<Scan>` filtrat după utilizatorul curent (`query.whereEqualTo("user", ParseUser.getCurrentUser())`).
- Se încearcă mai întâi încărcarea din cache local Parse (`query.fromLocalDatastore()`). Dacă nu există date locale, se face query la server.
- Rezultatele sunt afișate într-un `RecyclerView` cu `ScanAdapter`.

**ScanAdapter:**
- Folosește `Glide` pentru a încărca imaginea fiecărui scan din URL-ul Parse.
- Afișează rezultatul (REAL/FAKE), confidența și data.
- Indicatorul colorat (verde/roșu) din colțul cardului marchează vizual tipul rezultatului.
- La click pe un item, lansează `ScanDetailActivity` cu ID-ul scanării.

**Swipe to delete:**
- Implementat cu `ItemTouchHelper.SimpleCallback` — swipe stânga sau dreapta șterge scanarea.
- Se apelează `scan.deleteInBackground()` și `scan.unpinInBackground()` pentru a șterge din cloud și din cache local.

**ScanDetailActivity:**
- Primește ID-ul scanului, îl recuperează din Parse, afișează imaginea mare, rezultatul, confidența și data.
- Are un `RatingBar` de 5 stele prin care utilizatorul poate evalua acuratețea detecției — valoarea este salvată înapoi în obiectul Parse cu `scan.put("userRating", rating)`.

---

### Hartă

**Fișiere:** `MapFragment.java`, `fragment_map.xml`

Afișează pe o hartă Google Maps toate scanările care au locație GPS atașată.

**Cum funcționează:**
- La inițializare, `SupportMapFragment` este atașat dinamic și se apelează `getMapAsync(this)`.
- Când harta e gata (`onMapReady`), se face un `ParseQuery` pentru scanările cu locație (`query.whereExists("location")`).
- Pentru fiecare scan, se adaugă un `Marker` pe hartă la coordonatele `ParseGeoPoint` salvate.
- Titlul marker-ului este rezultatul (REAL/FAKE), snippet-ul este data scanării.
- Butonul FAB „recenter" repozitionează camera pe locația curentă GPS a utilizatorului.

---

### Statistici

**Fișiere:** `StatsFragment.java`, `ScanDbHelper.java`, `PieChartView.java`, `fragment_stats.xml`

Afișează statistici agregate: total scanări, câte REAL, câte FAKE, și un pie chart vizual.

**Cache SQLite (`ScanDbHelper`):**
- Extinde `SQLiteOpenHelper`, creează un tabel `scan_stats` cu coloanele `total`, `real_count`, `fake_count`.
- Metodele `updateStats(total, real, fake)` și `getStats()` scriu/citesc din baza de date locală.
- Scopul: statisticile sunt disponibile și offline, fără un nou query la server.

**Flux de date:**
1. La deschiderea `StatsFragment`, se citesc mai întâi statisticile din SQLite și se afișează imediat.
2. Simultan, se face un `ParseQuery` la server pentru toate scanările utilizatorului.
3. Când vine răspunsul, se actualizează SQLite-ul și UI-ul cu datele proaspete.

**PieChartView:**
- Custom View care extinde `View` și suprascrie `onDraw(Canvas canvas)`.
- Desenează un arc colorat (verde pentru REAL, roșu pentru FAKE) proporțional cu numărul de scanări.
- Calculează unghiurile cu formula: `sweepAngle = (count / total) * 360`.

---

### Profil și setări

**Fișiere:** `ProfileFragment.java`, `SettingsFragment.java`, `AvatarAdapter.java`

**Profil:**
- Afișează numele și emailul utilizatorului curent din `ParseUser.getCurrentUser()`.
- Avatar picker: un dialog cu `RecyclerView` în 4 coloane care afișează o listă de emoji-uri. La selectare, emoji-ul ales este salvat cu `user.put("avatarEmoji", emoji)` și afișat în profil.
- Butonul de logout apelează `ParseUser.logOutInBackground()` și întoarce utilizatorul la `MainActivity`.

**Setări:**
- **Dark Mode:** un `Switch` Material citește starea curentă din `SharedPreferences` și, la schimbare, apelează `AppCompatDelegate.setDefaultNightMode()` și salvează preferința. Schimbarea se aplică imediat fără restart.
- **Schimbare parolă:** un dialog cu `TextInputLayout` cere parola nouă, o setează cu `user.setPassword(newPassword)` și o salvează cu `user.saveInBackground()`.

---

### Tips

**Fișiere:** `TipsActivity.java`, `TipsAdapter.java`, `activity_tips.xml`, `item_tip.xml`

Afișează sfaturi despre cum să identifici deepfake-urile, fetchate dintr-un API JSON.

**Cum funcționează:**
- Request-ul HTTP se face pe un thread separat (pentru a nu bloca UI-ul) cu `java.net.HttpURLConnection`.
- Răspunsul JSON este parsat manual cu `org.json.JSONArray` și `JSONObject`.
- Fiecare obiect JSON are câmpurile `title` și `body`, care sunt afișate în `ListView` prin `TipsAdapter`.
- În timp ce datele se încarcă, un `ProgressBar` este vizibil. La finalizare, se ascunde.

---

## Modele de date

### `Scan` (ParseObject)

| Câmp | Tip | Descriere |
|---|---|---|
| `user` | `ParseUser` (Pointer) | Utilizatorul care a efectuat scanarea |
| `result` | `String` | „REAL" sau „FAKE" |
| `confidence` | `int` | Scor de confidență (0–100) |
| `image` | `ParseFile` | Imaginea analizată |
| `location` | `ParseGeoPoint` | Coordonate GPS (opțional) |
| `userRating` | `float` | Rating 1–5 acordat de utilizator |
| `createdAt` | `Date` | Generat automat de Parse |

---

## Arhitectura aplicației

```
┌─────────────────────────────────────────────┐
│                HomeActivity                  │
│   ┌──────────────────────────────────────┐  │
│   │         FragmentContainer            │  │
│   │                                      │  │
│   │  DetectFragment  HistoryFragment     │  │
│   │  MapFragment     StatsFragment       │  │
│   │  ProfileFragment SettingsFragment    │  │
│   └──────────────────────────────────────┘  │
│              BottomNavigationView            │
└─────────────────────────────────────────────┘
         │                    │
         ▼                    ▼
   Back4App (Parse)      SQLite local
   - ParseUser           - scan_stats
   - Scan objects        (cache offline)
   - ParseFile (images)
   - ParseGeoPoint
```

Navigarea se face exclusiv prin `BottomNavigationView` + `FragmentManager.replace()`. Fiecare tab swap-uiește fragment-ul curent din container, păstrând starea `HomeActivity`.

---

## Permisiuni

Declarate în `AndroidManifest.xml`:

| Permisiune | Motiv |
|---|---|
| `INTERNET` | Comunicare cu Back4App și fetch tips |
| `ACCESS_NETWORK_STATE` | Verificare conexiune înainte de request-uri |
| `READ_MEDIA_IMAGES` (API 33+) | Selectare imagini din galerie |
| `READ_EXTERNAL_STORAGE` (API ≤ 32) | Selectare imagini pe Android mai vechi |
| `ACCESS_FINE_LOCATION` | Locație GPS precisă la momentul scanării |
| `ACCESS_COARSE_LOCATION` | Locație aproximativă (fallback) |

---

## Configurare și rulare

1. **Clonează repo-ul** și deschide-l în Android Studio.

2. **Creează fișierul `local.properties`** (dacă nu există) și adaugă:
   ```
   BACK4APP_APP_ID=<your_app_id>
   BACK4APP_CLIENT_KEY=<your_client_key>
   BACK4APP_SERVER_URL=https://parseapi.back4app.com
   MAPS_API=<your_google_maps_api_key>
   ```

3. **Back4App:** creează un cont pe [back4app.com](https://back4app.com), un proiect nou, și copiază credențialele.

4. **Google Maps API:** activează Maps SDK for Android în Google Cloud Console și copiază API Key-ul.

5. **Rulează** pe un device fizic sau emulator cu API 24+.
