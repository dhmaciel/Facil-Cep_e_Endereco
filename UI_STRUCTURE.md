# UI Structure - Visual Layout

## Screen Hierarchy

```
MainComposeActivity
├── MainApp (Scaffold with BottomNavigation)
    ├── Search Screen (selectedBottomNavIndex = 0)
    │   ├── Header: "Consulta CEP Brasil"
    │   ├── Switch Tabs: [CEP] [ADDRESS]
    │   │
    │   ├── CEP Tab Content
    │   │   ├── Search Form
    │   │   │   ├── TextField: "Enter ZIP code"
    │   │   │   └── Button: "SEARCH"
    │   │   ├── Recent Searches (5 items max)
    │   │   │   └── Cards (clickable, with × delete)
    │   │   └── Native Ad
    │   │
    │   └── ADDRESS Tab Content
    │       ├── Search Form
    │       │   ├── Dropdown: "State"
    │       │   ├── TextField: "City"
    │       │   ├── TextField: "Street"
    │       │   └── Button: "SEARCH"
    │       ├── Recent Searches (5 items max)
    │       │   └── Cards (clickable, with × delete)
    │       └── Native Ad
    │
    ├── Favorites Screen (selectedBottomNavIndex = 1)
    │   ├── Header: "Favorites"
    │   ├── Empty State OR
    │   └── Favorites List
    │       └── Cards (clickable, with × delete)
    │
    └── Results Screen (separate route)
        ├── TopBar with Back Button
        ├── Results List (scrollable)
        │   └── Result Cards (CEP details)
        └── Banner Ad (at bottom)
```

## Component Breakdown

### 1. Switch Tabs Component
```
┌─────────────────────────────────┐
│  ┌─────────────┬──────────────┐ │
│  │    CEP      │   ADDRESS    │ │  ← Inactive: transparent bg
│  │  (active)   │              │ │  ← Active: green bg
│  └─────────────┴──────────────┘ │
└─────────────────────────────────┘
```

### 2. Recent Search Card
```
┌─────────────────────────────────┐
│  Av. João César de Oliveira   × │  ← primaryText + delete icon
│  Contagem                       │  ← secondaryText
└─────────────────────────────────┘
```

### 3. Search Form (CEP)
```
┌─────────────────────────────────┐
│  🔍 Enter ZIP code              │  ← TextField with search icon
│                                 │
└─────────────────────────────────┘

┌─────────────────────────────────┐
│           SEARCH                │  ← Full-width button
└─────────────────────────────────┘
```

### 4. Search Form (Address)
```
┌─────────────────────────────────┐
│  State ▼                        │  ← Dropdown
└─────────────────────────────────┘

┌─────────────────────────────────┐
│  City                           │  ← TextField
└─────────────────────────────────┘

┌─────────────────────────────────┐
│  Street                         │  ← TextField
└─────────────────────────────────┘

┌─────────────────────────────────┐
│           SEARCH                │  ← Full-width button
└─────────────────────────────────┘
```

### 5. Bottom Navigation
```
┌──────────────────┬──────────────┐
│   🔍 Search      │  ⭐ Favorites │
└──────────────────┴──────────────┘
```

## Color Scheme

### Light Mode
- **Primary**: #2ECC71 (Green)
- **On Primary**: #FFFFFF (White)
- **Surface**: #FDFCFF (Almost white)
- **Background**: #FDFCFF
- **Surface Variant**: Light gray (for switch inactive state)

### Dark Mode
- **Primary**: #5DE1A2 (Light green)
- **On Primary**: #003A1F (Dark green)
- **Surface**: #1A1C1E (Dark gray)
- **Background**: #1A1C1E

## Spacing & Sizing

- **Horizontal Padding**: 16dp (standard)
- **Vertical Spacing**: 8dp-16dp
- **Button Height**: 50dp
- **Card Elevation**: 1-2dp
- **Border Radius**: 6-8dp
- **History Limit**: 5 items per tab

## Typography

- **Header**: 18sp, Bold
- **Tab Label**: 14sp, Bold
- **Button**: 16sp, Bold
- **Primary Text**: 16sp, Medium
- **Secondary Text**: 14sp, Regular
- **Label Text**: 12sp, Bold (for "RECENT SEARCHES")

## Interactions

### Tap Actions
1. **Switch Tab** → Changes between CEP/ADDRESS
2. **Recent Search Card** → Replays the search
3. **Delete Icon (×)** → Removes from history
4. **Search Button** → Performs search
5. **Bottom Nav Item** → Switches between Search/Favorites

### States
- **Idle**: Default state
- **Loading**: Shows CircularProgressIndicator
- **Success**: Navigates to Results screen
- **Error**: Shows error card with message

## Data Flow

```
User Action (Search)
    ↓
ViewModel.searchByCep() or searchByAddress()
    ↓
Repository.search...()
    ↓
API Call (ViaCEP)
    ↓
Result ← Success/Error
    ↓
Save to SearchHistory (Room DB)
    ↓
Update UI State
    ↓
Navigate to Results (if Success)
```

## Database Schema

### SearchHistory Table
```sql
CREATE TABLE search_history (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    searchType TEXT NOT NULL,     -- 'CEP' or 'ADDRESS'
    cep TEXT,                      -- For CEP searches
    uf TEXT,                       -- For address searches
    cidade TEXT,                   -- For address searches
    logradouro TEXT,               -- For address searches
    primaryText TEXT NOT NULL,     -- Display text
    secondaryText TEXT NOT NULL,   -- Display text
    timestamp INTEGER NOT NULL,    -- Unix timestamp
    isFavorite INTEGER NOT NULL    -- 0 or 1 (boolean)
);
```

### Queries Used
- Get recent CEP searches (limit 5)
- Get recent Address searches (limit 5)
- Get favorites
- Insert new search
- Delete by ID
- Update favorite status

---

**Note**: The old `CepSearchScreen.kt` is kept for reference but is not used in the new UI flow. The app now uses `NewCepSearchScreen.kt` as the main entry point.
