# Ad Implementation Summary

## Current Ad Strategy ✅

The app correctly implements a **dual ad strategy** with different ad types for different screens:

### 1. Main Search Screen (CEP/Address Tabs)
**Ad Type**: Native Ad (Fixed at Bottom)

**Location**: `MainComposeActivity.kt` (lines 109-118)

```kotlin
// Fixed native ad at bottom (only on main screen, not results)
if (navController.currentBackStackEntry?.destination?.route == "main") {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 8.dp
    ) {
        NativeAdComposable(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}
```

**Behavior:**
- ✅ Loads once when entering main screen
- ✅ Persists when switching between CEP ↔ Address tabs
- ✅ Hidden when navigating to results screen
- ✅ Reappears when returning to main screen

**Benefits:**
- Rich, engaging ad format with images, text, and CTA button
- Better user experience (no reload on tab switch)
- Higher CPM rates typically

---

### 2. Results Screen
**Ad Type**: Banner Ad (Fixed at Bottom)

**Location**: `ResultsScreen.kt` (line 64)

```kotlin
Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
    LazyColumn(
        modifier = Modifier.weight(1f),
        // ... results content
    ) {
        items(results) { result ->
            ResultCard(result)
        }
    }
    // Banner Ad at the bottom
    BannerAdView()
}
```

**Behavior:**
- ✅ Loads when results screen is shown
- ✅ Fixed at bottom below scrollable results
- ✅ Stays visible while user scrolls through results
- ✅ Destroyed when user navigates back

**Benefits:**
- Simple, non-intrusive format
- Always visible (doesn't scroll away)
- Fast loading
- Good for results-focused screens

---

## Visual Layout

### Main Screen (CEP/Address Tabs)

```
┌─────────────────────────────────┐
│   Consulta CEP Brasil            │
├─────────────────────────────────┤
│  [CEP] [ADDRESS]                │
├─────────────────────────────────┤
│                                  │
│  Search Form                     │
│                                  │
│  Recent Searches (scrollable)    │
│                                  │
│                                  │
├─────────────────────────────────┤
│  📱 NATIVE AD                   │ ← Rich ad format
│  ⭐⭐⭐⭐                        │    with image, text,
│  [App Name]                      │    rating, CTA
│  Description text here...        │
│  [INSTALL]                       │
└─────────────────────────────────┘
```

### Results Screen

```
┌─────────────────────────────────┐
│  ← Resultados                   │
├─────────────────────────────────┤
│                                  │
│  CEP: 12345-678                 │
│  Logradouro: Rua Example        │
│  Bairro: Centro                 │
│                                  │
│  (Scrollable Results)            │
│                                  │
│                                  │
├─────────────────────────────────┤
│  📊 Banner Ad 320x50            │ ← Simple banner
└─────────────────────────────────┘
```

---

## Ad Loading Timeline

```
App Launch
    ↓
Main Screen shown
    ↓
Native Ad: Request → Loading → Displayed ✅
    ↓
User searches → Results Screen
    ↓
Native Ad: Hidden (but kept in memory)
Banner Ad: Request → Loading → Displayed ✅
    ↓
User taps back → Main Screen
    ↓
Native Ad: Reappears (same instance) ✅
Banner Ad: Destroyed
```

---

## Ad Configuration

### Native Ad
- **Unit ID**: From `BuildConfig.NATIVE_AD_UNIT_ID`
- **Format**: Native advanced
- **Size**: Flexible (adapts to content)
- **Location**: Bottom of main screen
- **Lifecycle**: Persists across tab switches

### Banner Ad
- **Unit ID**: From `BuildConfig.BANNER_AD_UNIT_ID`
- **Format**: Standard banner
- **Size**: 320x50 (BANNER)
- **Location**: Bottom of results screen
- **Lifecycle**: Created/destroyed with results screen

---

## Why This Strategy?

### Native Ad on Main Screen
✅ **Better engagement**: Users spend more time on main screen  
✅ **Higher CTR**: Rich format with call-to-action  
✅ **Better UX**: Doesn't reload when switching tabs  
✅ **Higher revenue**: Native ads typically have higher CPM

### Banner Ad on Results Screen
✅ **Non-intrusive**: Users are focused on results  
✅ **Always visible**: Fixed position while scrolling  
✅ **Fast loading**: Simple format loads quickly  
✅ **Appropriate**: Results are temporary, banner is simple

---

## Implementation Details

### Conditional Rendering
The native ad uses navigation route checking to determine visibility:

```kotlin
if (navController.currentBackStackEntry?.destination?.route == "main") {
    NativeAdComposable() // Only show on main screen
}
```

This ensures:
- Native ad is **only** on main screen
- Banner ad is **only** on results screen
- No ad conflicts or overlaps
- Clean memory management

### Ad Reuse Optimization
The native ad is **not** recreated when:
- Switching between CEP and Address tabs
- Returning from results screen

This provides:
- Smoother user experience
- Lower data usage
- Better performance
- Fewer ad requests

---

## Testing Scenarios

### Scenario 1: Main Screen Navigation
1. ✅ Open app → Native ad loads
2. ✅ Switch to Address tab → Native ad stays
3. ✅ Switch back to CEP tab → Native ad stays
4. ✅ No flicker or reload

### Scenario 2: Search Flow
1. ✅ Search from main screen → Results shown
2. ✅ Native ad hidden, Banner ad shown
3. ✅ Tap back → Native ad reappears
4. ✅ Banner ad destroyed

### Scenario 3: Multiple Searches
1. ✅ Search #1 → Results + Banner ad
2. ✅ Back → Main + Native ad
3. ✅ Search #2 → Results + New Banner ad
4. ✅ Native ad memory preserved

---

## Ad Unit IDs

Configured in `build.gradle`:

**Debug (Test Ads):**
- Native: `ca-app-pub-3940256099942544/2247696110`
- Banner: `ca-app-pub-3940256099942544/6300978111`

**Release (Production):**
- Native: From `local.properties`
- Banner: From `local.properties`

To configure production ads, add to `local.properties`:
```properties
NATIVE_AD_UNIT_ID_RELEASE=ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX
BANNER_AD_UNIT_ID_RELEASE=ca-app-pub-XXXXXXXXXXXXXXXX/XXXXXXXXXX
```

---

## Summary

✅ **Main Screen**: Native Ad (rich, engaging, persistent)  
✅ **Results Screen**: Banner Ad (simple, non-intrusive)  
✅ **No Conflicts**: Different ads for different screens  
✅ **Optimized**: Minimal reloading, better UX  
✅ **Revenue**: Balanced strategy for better monetization

**Status**: ✅ Correctly Implemented  
**Version**: 3.2  
**Last Updated**: January 19, 2026
