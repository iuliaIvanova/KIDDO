package com.example.parentingsupport.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.location.Location
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.parentingsupport.ui.components.BottomNavBar
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.CircularBounds
import com.google.android.libraries.places.api.model.PhotoMetadata
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchPhotoRequest
import com.google.android.libraries.places.api.net.SearchByTextRequest
import com.google.android.libraries.places.api.net.SearchNearbyRequest
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.text.Normalizer

private val BeigeBackground = Color(0xFFF6F1E8)
private val PurpleSoft = Color(0xFF8E7AE6)
private val PurpleDark = Color(0xFF3D3170)
private val PurpleVeryLight = Color(0xFFEFE8FB)
private val TextMuted = Color(0xFF8C7BAE)
private val TextDeep = Color(0xFF20164F)
private val GreenAccent = Color(0xFF19A463)
private val SoftGreen = Color(0xFFEAF8EF)
private val SoftBlue = Color(0xFFEAF4FF)
private val SoftYellow = Color(0xFFFFF4D8)
private val SurfaceBorder = Color(0xFFE8DEEF)


private data class DiscoverCategory(
    val title: String,
    val icon: ImageVector,
    val placeTypes: List<String>,
    val accentColor: Color,
    val textQuery: String? = null,
    val excludedPlaceTypes: Set<String> = emptySet(),
    val excludedNameTerms: Set<String> = emptySet()
)

private data class KidPlace(
    val id: String,
    val name: String,
    val type: String,
    val distanceMeters: Int,
    val rating: Double?,
    val address: String = "",
    val icon: ImageVector,
    val location: LatLng,
    val photoMetadata: PhotoMetadata? = null,
    val photoBitmap: Bitmap? = null
)

@Composable
fun DiscoverScreen(navController: NavController) {
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val placesClient = remember { Places.createClient(context) }

    var selectedCategory by remember { mutableStateOf("All") }
    var locationText by remember { mutableStateOf("Tap to allow location") }
    var userLocation by remember { mutableStateOf<LatLng?>(null) }
    var places by remember { mutableStateOf<List<KidPlace>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var favoritePlaces by remember { mutableStateOf<List<FavoritePlaceData>>(emptyList()) }
    val userId = FirebaseAuth.getInstance().currentUser?.uid
    val favoritesOwnerKey = userId ?: "guest"
    val favoritePlaceIds = favoritePlaces.map { it.id }.toSet()

    LaunchedEffect(favoritesOwnerKey) {
        val localFavorites = DiscoverFavoritesLocalStore.load(context, favoritesOwnerKey)
        val deletedIds = DiscoverFavoritesLocalStore.deletedIds(context, favoritesOwnerKey)
        favoritePlaces = localFavorites.filterNot { it.id in deletedIds }

        if (userId != null) {
            val cloudCollection = FirebaseFirestore.getInstance()
                .collection("users")
                .document(userId)
                .collection("discoverFavorites")

            cloudCollection.get().addOnSuccessListener { result ->
                val cloudFavorites = result.documents
                    .mapNotNull { FavoritePlaceData.fromMap(it.data.orEmpty()) }
                    .filterNot { it.id in deletedIds }

                val merged = (cloudFavorites + localFavorites)
                    .filterNot { it.id in deletedIds }
                    .associateBy { it.id }
                    .values
                    .toList()

                favoritePlaces = merged
                DiscoverFavoritesLocalStore.save(context, favoritesOwnerKey, merged)

                merged.forEach { favorite ->
                    cloudCollection.document(favorite.id)
                        .set(favorite.toMap(), SetOptions.merge())
                }

                deletedIds.forEach { deletedId ->
                    cloudCollection.document(deletedId).delete()
                        .addOnSuccessListener {
                            DiscoverFavoritesLocalStore.clearDeleted(
                                context,
                                favoritesOwnerKey,
                                deletedId
                            )
                        }
                }
            }
        }
    }


    val categories = remember {
        listOf(
            DiscoverCategory(
                title = "All",
                icon = Icons.Default.Apps,
                placeTypes = listOf(
                    "park",
                    "city_park",
                    "playground",
                    "indoor_playground",
                    "amusement_center",
                    "cafe",
                    "coffee_shop",
                    "library",
                    "book_store",
                    "cultural_center",
                    "performing_arts_theater",
                    "movie_theater",
                    "bowling_alley",
                    "skateboard_park",
                    "video_arcade",
                    "planetarium",
                    "aquarium",
                    "zoo"
                ),
                accentColor = Color(0xFF8E7AE6),
                textQuery = "kid-friendly places and family activities for children"
            ),
            DiscoverCategory(
                title = "Parks",
                icon = Icons.Default.Park,
                placeTypes = listOf("park", "city_park"),
                accentColor = Color(0xFF67C587),
                excludedNameTerms = setOf("iulius town", "parc utvin")
            ),
            DiscoverCategory(
                title = "Playground",
                icon = Icons.Default.Castle,
                placeTypes = listOf("playground"),
                accentColor = Color(0xFF9A7BFF),
                excludedPlaceTypes = setOf("indoor_playground", "amusement_center")
            ),
            DiscoverCategory(
                title = "Indoor",
                icon = Icons.Default.Home,
                placeTypes = listOf(
                    "indoor_playground",
                    "amusement_center",
                    "video_arcade",
                    "bowling_alley"
                ),
                accentColor = Color(0xFF5C9DED),
                textQuery = "indoor playgrounds and indoor entertainment for children",
                excludedPlaceTypes = setOf(
                    "preschool",
                    "primary_school",
                    "secondary_school",
                    "school",
                    "university",
                    "child_care_agency"
                ),
                excludedNameTerms = setOf(
                    "gradinita",
                    "kindergarten",
                    "school",
                    "scoala",
                    "liceu",
                    "cresa",
                    "daycare",
                    "nursery",
                    "afterschool",
                    "kiddoteka"
                )
            ),
            DiscoverCategory(
                title = "Cafe",
                icon = Icons.Default.Coffee,
                placeTypes = listOf("cafe", "coffee_shop"),
                accentColor = Color(0xFFE8954A),
                textQuery = "kid-friendly cafes with a children's play area",
                excludedPlaceTypes = setOf("bar", "night_club", "casino")
            ),
            DiscoverCategory(
                title = "Library",
                icon = Icons.Default.LocalLibrary,
                placeTypes = listOf("library", "book_store", "cultural_center", "community_center"),
                accentColor = Color(0xFFFF5C93),
                textQuery = "children's libraries, children's bookstores and reading rooms",
                excludedPlaceTypes = setOf(
                    "preschool",
                    "primary_school",
                    "secondary_school",
                    "school",
                    "university"
                ),
                excludedNameTerms = setOf(
                    "politehnica",
                    "polytechnic university",
                    "universitatea",
                    "university library",
                    "biblioteca universitara",
                    "universitara",
                    "universitar",
                    "academic",
                    "facultate"
                )
            ),
            DiscoverCategory(
                title = "Family",
                icon = Icons.Default.Event,
                placeTypes = listOf(
                    "indoor_playground",
                    "amusement_center",
                    "amusement_park",
                    "performing_arts_theater",
                    "opera_house",
                    "movie_theater",
                    "bowling_alley",
                    "skateboard_park",
                    "ice_skating_rink",
                    "video_arcade",
                    "cultural_center",
                    "museum",
                    "planetarium",
                    "aquarium",
                    "zoo",
                    "swimming_pool",
                    "miniature_golf_course",
                    "go_karting_venue"
                ),
                accentColor = Color(0xFFEF6C9A),
                excludedNameTerms = setOf(
                    "casa tineretului",
                    "scart loc lejer",
                    "muzeul consumatorului comunist"
                )
            ),
            DiscoverCategory(
                title = "Favorites",
                icon = Icons.Default.Favorite,
                placeTypes = emptyList(),
                accentColor = Color(0xFFFF5C93)
            )
        )
    }



    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return fine || coarse
    }

    fun openDirections(place: KidPlace) {
        val uri = Uri.parse("google.navigation:q=${place.location.latitude},${place.location.longitude}")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.google.android.apps.maps")
        }

        runCatching {
            context.startActivity(intent)
        }.onFailure {
            val fallbackUri = Uri.parse("geo:0,0?q=${place.location.latitude},${place.location.longitude}(${Uri.encode(place.name)})")
            context.startActivity(Intent(Intent.ACTION_VIEW, fallbackUri))
        }
    }

    fun loadPlacePhotos(items: List<KidPlace>) {
        items.forEach { item ->
            val metadata = item.photoMetadata ?: return@forEach

            val request = FetchPhotoRequest.builder(metadata)
                .setMaxWidth(360)
                .setMaxHeight(360)
                .build()

            placesClient.fetchPhoto(request)
                .addOnSuccessListener { response ->
                    places = places.map { current ->
                        if (current.id == item.id) {
                            current.copy(photoBitmap = response.bitmap)
                        } else {
                            current
                        }
                    }
                }
        }
    }

    fun searchPlacesNearby(center: LatLng, category: DiscoverCategory) {
        isLoading = true
        locationText = "Searching nearby places..."

        val fields = listOf(
            Place.Field.ID,
            Place.Field.DISPLAY_NAME,
            Place.Field.LOCATION,
            Place.Field.RATING,
            Place.Field.FORMATTED_ADDRESS,
            Place.Field.TYPES,
            Place.Field.PRIMARY_TYPE,
            Place.Field.PHOTO_METADATAS
        )

        val area = CircularBounds.newInstance(center, 10_000.0)

        fun usePlaces(foundPlaces: List<Place>) {
            val mappedPlaces = foundPlaces
                .asSequence()
                .filter { place -> isRelevantForCategory(place, category) }
                .mapNotNull { place ->
                    val placeLocation = place.location ?: return@mapNotNull null
                    val distance = FloatArray(1)

                    Location.distanceBetween(
                        center.latitude,
                        center.longitude,
                        placeLocation.latitude,
                        placeLocation.longitude,
                        distance
                    )

                    val placeType = readablePlaceType(
                        primaryType = place.primaryType,
                        placeTypes = place.placeTypes,
                        categoryTitle = category.title
                    )

                    KidPlace(
                        id = place.id ?: place.displayName ?: "${placeLocation.latitude},${placeLocation.longitude}",
                        name = place.displayName ?: "Place nearby",
                        type = placeType,
                        distanceMeters = distance[0].toInt(),
                        rating = place.rating,
                        address = place.formattedAddress.orEmpty(),
                        icon = iconForPlaceType(placeType),
                        location = placeLocation,
                        photoMetadata = place.photoMetadatas?.firstOrNull()
                    )
                }
                .distinctBy { it.id }
                .filter { it.distanceMeters <= 100_000 }
                .sortedBy { it.distanceMeters }
                .take(15)
                .toList()

            places = mappedPlaces
            loadPlacePhotos(mappedPlaces)

            locationText = "Location enabled"
            isLoading = false
        }

        fun handleFailure() {
            places = emptyList()
            locationText = "Could not load nearby places"
            isLoading = false
        }

        val query = category.textQuery
        if (query != null) {
            val request = SearchByTextRequest.builder(query, fields)
                .setLocationBias(area)
                .setMaxResultCount(20)
                .build()

            placesClient.searchByText(request)
                .addOnSuccessListener { response -> usePlaces(response.places) }
                .addOnFailureListener { handleFailure() }
        } else {
            val request = SearchNearbyRequest.builder(area, fields)
                .setIncludedTypes(category.placeTypes)
                .setMaxResultCount(15)
                .build()

            placesClient.searchNearby(request)
                .addOnSuccessListener { response -> usePlaces(response.places) }
                .addOnFailureListener { handleFailure() }
        }
    }

    fun selectedSearchCategory(): DiscoverCategory {
        val title = if (selectedCategory == "Favorites") "All" else selectedCategory
        return categories.first { it.title == title }
    }

    @SuppressLint("MissingPermission")
    fun detectCurrentLocation() {
        if (!hasLocationPermission()) return

        isLoading = true
        locationText = "Detecting your location..."

        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            CancellationTokenSource().token
        ).addOnSuccessListener { location ->
            if (location == null) {
                locationText = "Location unavailable"
                isLoading = false
                return@addOnSuccessListener
            }

            val current = LatLng(location.latitude, location.longitude)
            userLocation = current

            searchPlacesNearby(current, selectedSearchCategory())
        }.addOnFailureListener {
            locationText = "Location unavailable"
            isLoading = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (granted) {
            detectCurrentLocation()
        } else {
            locationText = "Location permission denied"
        }
    }

    LaunchedEffect(selectedCategory) {
        val current = userLocation ?: return@LaunchedEffect

        if (selectedCategory != "Favorites") {
            searchPlacesNearby(current, selectedSearchCategory())
        }
    }
    val displayedPlaces = if (selectedCategory == "Favorites") {
        favoritePlaces.map { favorite ->
            places.firstOrNull { it.id == favorite.id } ?: KidPlace(
                id = favorite.id,
                name = favorite.name,
                type = favorite.type,
                distanceMeters = userLocation?.let { current ->
                    val result = FloatArray(1)
                    Location.distanceBetween(
                        current.latitude,
                        current.longitude,
                        favorite.latitude,
                        favorite.longitude,
                        result
                    )
                    result[0].toInt()
                } ?: favorite.distanceMeters,
                rating = favorite.rating,
                address = favorite.address,
                icon = iconForPlaceType(favorite.type),
                location = LatLng(favorite.latitude, favorite.longitude)
            )
        }.sortedBy { it.distanceMeters }
    } else {
        places
    }

    Scaffold(
        containerColor = Color(0xFFF1EAFB),
        bottomBar = { BottomNavBar(navController) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            BeigeBackground,
                            BeigeBackground,
                            Color(0xFFF1EAFB)
                        )
                    )
                )
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 32.dp, bottom = 6.dp)
        ) {
            item {

                DiscoverHeader(
                    onBackClick = { navController.popBackStack() }
                )
                Spacer(modifier = Modifier.height(18.dp))

                LocationCard(
                    locationText = locationText,
                    onClick = {
                        if (hasLocationPermission()) {
                            detectCurrentLocation()
                        } else {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))


                FloatingMapSection(
                    categories = categories,
                    selectedCategory = selectedCategory,
                    onCategoryClick = { selectedCategory = it.title },
                    userLocation = userLocation,
                    places = displayedPlaces
                )


                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = if (selectedCategory == "Family") {
                            "Family activities nearby"
                        } else {
                            "Nearby places"
                        },
                        color = PurpleDark,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Text(
                        text = if (isLoading) "Loading..." else "Sort: Nearest",
                        color = PurpleSoft,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            if (displayedPlaces.isEmpty() && !isLoading) {
                item {
                    EmptyPlacesCard(
                        text = when {
                            userLocation == null -> "Tap My Location to find kid-friendly places nearby."
                            selectedCategory == "Favorites" -> "Tap the heart on a place to save it here."
                            selectedCategory == "Family" -> "No family activities found nearby. Try again later or another area."
                            else -> "No places found nearby. Try another category."
                        }
                    )
                }
            }

            items(displayedPlaces) { place ->
                PlaceCard(
                    place = place,
                    isFavorite = favoritePlaceIds.contains(place.id),
                    onFavoriteClick = {
                        if (favoritePlaceIds.contains(place.id)) {
                            favoritePlaces = favoritePlaces.filterNot { it.id == place.id }
                            DiscoverFavoritesLocalStore.save(context, favoritesOwnerKey, favoritePlaces)
                            DiscoverFavoritesLocalStore.markDeleted(context, favoritesOwnerKey, place.id)
                            userId?.let { uid ->
                                FirebaseFirestore.getInstance()
                                    .collection("users").document(uid)
                                    .collection("discoverFavorites").document(place.id)
                                    .delete()
                                    .addOnSuccessListener {
                                        DiscoverFavoritesLocalStore.clearDeleted(
                                            context,
                                            favoritesOwnerKey,
                                            place.id
                                        )
                                    }
                            }
                        } else {
                            DiscoverFavoritesLocalStore.clearDeleted(
                                context,
                                favoritesOwnerKey,
                                place.id
                            )
                            val favorite = FavoritePlaceData(
                                id = place.id,
                                name = place.name,
                                address = place.address,
                                type = place.type,
                                latitude = place.location.latitude,
                                longitude = place.location.longitude,
                                rating = place.rating,
                                distanceMeters = place.distanceMeters
                            )
                            favoritePlaces = (favoritePlaces + favorite).distinctBy { it.id }
                            DiscoverFavoritesLocalStore.save(context, favoritesOwnerKey, favoritePlaces)
                            userId?.let { uid ->
                                FirebaseFirestore.getInstance()
                                    .collection("users").document(uid)
                                    .collection("discoverFavorites").document(place.id)
                                    .set(favorite.toMap(), SetOptions.merge())
                            }
                        }
                    },
                    onDirectionsClick = { openDirections(place) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
@Composable
private fun FloatingMapSection(
    categories: List<DiscoverCategory>,
    selectedCategory: String,
    onCategoryClick: (DiscoverCategory) -> Unit,
    userLocation: LatLng?,
    places: List<KidPlace>
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
        ) {
            items(categories) { category ->
                FloatingCategoryItem(
                    category = category,
                    selected = selectedCategory == category.title,
                    onClick = { onCategoryClick(category) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        RealMapCard(
            userLocation = userLocation,
            places = places,
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
        )
    }
}

@Composable
private fun FloatingCategoryItem(
    category: DiscoverCategory,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(62.dp)
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(if (selected) 54.dp else 48.dp)
                .shadow(
                    elevation = if (selected) 14.dp else 7.dp,
                    shape = CircleShape,
                    ambientColor = category.accentColor.copy(alpha = 0.22f),
                    spotColor = category.accentColor.copy(alpha = 0.18f)
                )
                .clip(CircleShape)
                .background(if (selected) category.accentColor else Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = category.title,
                tint = if (selected) Color.White else category.accentColor,
                modifier = Modifier.size(if (selected) 25.dp else 22.dp)
            )
        }

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = category.title,
            color = PurpleDark,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}




@Composable
private fun DiscoverHeader(
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable { onBackClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = PurpleDark,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = "Discover Nearby",
                color = PurpleDark,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = "Find amazing places for your child 💜",
                color = TextMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}


@Composable
private fun LocationCard(
    locationText: String,
    onClick: () -> Unit
) {
    val isEnabled = locationText == "Location enabled"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(82.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(
                        if (isEnabled) Color(0xFFE8F4FF) else PurpleVeryLight
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = if (isEnabled) Color(0xFF2F80ED) else PurpleSoft,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "My Location",
                    color = PurpleDark,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = locationText,
                    color = TextMuted,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (isEnabled) Color(0xFFE8F4FF) else PurpleVeryLight)
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text(
                    text = if (isEnabled) "Active" else "Allow",
                    color = if (isEnabled) Color(0xFF2F80ED) else PurpleSoft,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "›",
                color = TextMuted,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


@Composable
private fun CategoryChip(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(104.dp)
            .height(98.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        border = if (selected) BorderStroke(1.5.dp, accentColor) else null,
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (selected) 12.dp else 7.dp
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (selected) {
                        Brush.verticalGradient(
                            listOf(
                                accentColor.copy(alpha = 0.18f),
                                Color.White
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(Color.White, Color.White)
                        )
                    }
                )
                .padding(10.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(23.dp)
                    )
                }

                Column {
                    Text(
                        text = title,
                        color = PurpleDark,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )

                    Text(
                        text = subtitle,
                        color = TextMuted,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}


@Composable
private fun RealMapCard(
    userLocation: LatLng?,
    places: List<KidPlace>,
    modifier: Modifier = Modifier
) {
    val startLocation = userLocation ?: LatLng(44.4268, 26.1025)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(startLocation, 13f)
    }

    LaunchedEffect(userLocation) {
        userLocation?.let {
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(it, 14f)
            )
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = false,
                    myLocationButtonEnabled = false,
                    mapToolbarEnabled = false
                )
            ) {
                userLocation?.let {
                    Marker(
                        state = MarkerState(position = it),
                        title = "My Location",
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
                    )
                }

                places.forEach { place ->
                    Marker(
                        state = MarkerState(position = place.location),
                        title = place.name,
                        snippet = "${place.type} • ${formatDistance(place.distanceMeters)}",
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET)
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaceCard(
    place: KidPlace,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onDirectionsClick: () -> Unit
){
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(116.dp),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(PurpleVeryLight),
                contentAlignment = Alignment.Center
            ) {
                if (place.photoBitmap != null) {
                    Image(
                        bitmap = place.photoBitmap.asImageBitmap(),
                        contentDescription = place.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = place.icon,
                        contentDescription = null,
                        tint = PurpleSoft,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = place.name,
                    color = PurpleDark,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${place.type} • ${formatDistance(place.distanceMeters)}",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InfoPill(
                        icon = Icons.Default.Star,
                        text = "${place.rating ?: 4.6}",
                        background = Color(0xFFFFF5D7),
                        contentColor = Color(0xFFE2A51A)
                    )

                    InfoPill(
                        text = "Open now",
                        background = Color(0xFFEAF8EF),
                        contentColor = Color(0xFF3F9F68)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PurpleSoft)
                        .clickable { onDirectionsClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = "Directions",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) Color(0xFFFF5C93) else PurpleSoft,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onFavoriteClick() }
                )
            }
        }
    }
}

@Composable
private fun InfoPill(
    text: String,
    background: Color,
    contentColor: Color,
    icon: ImageVector? = null
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(background)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(13.dp)
            )

            Spacer(modifier = Modifier.width(3.dp))
        }

        Text(
            text = text,
            color = contentColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun EmptyPlacesCard(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(
            28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 9.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(PurpleVeryLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = PurpleSoft,
                    modifier = Modifier.size(25.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Start nearby discovery",
                    color = PurpleDark,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = text,
                    color = TextMuted,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2
                )
            }
        }
    }
}

private fun isRelevantForCategory(
    place: Place,
    category: DiscoverCategory
): Boolean {
    val allTypes = buildSet {
        place.primaryType?.let { add(it) }
        place.placeTypes?.let { addAll(it) }
    }
    val placeName = normalizeForSearch(place.displayName.orEmpty())

    if (allTypes.any(category.excludedPlaceTypes::contains)) return false
    if (category.excludedNameTerms.any(placeName::contains)) return false

    return when (category.title) {
        "Playground" -> "playground" in allTypes &&
                place.primaryType != "park" &&
                place.primaryType != "city_park" &&
                "indoor_playground" !in allTypes &&
                "amusement_center" !in allTypes

        "Parks", "Indoor", "Cafe", "Library", "Family", "All" ->
            allTypes.any(category.placeTypes::contains)

        else -> true
    }
}

private fun normalizeForSearch(value: String): String {
    return Normalizer.normalize(value.lowercase(), Normalizer.Form.NFD)
        .replace("\\p{M}+".toRegex(), "")
}

private fun readablePlaceType(
    primaryType: String?,
    placeTypes: List<String>?,
    categoryTitle: String
): String {
    when (categoryTitle) {
        "Parks" -> return "Park"
        "Playground" -> return "Outdoor playground"
        "Indoor" -> return "Indoor fun"
        "Cafe" -> return "Kid-friendly cafe"
        "Library" -> return "Children's reading"
        "Family" -> return "Family activity"
    }

    val allTypes = mutableListOf<String>()

    if (primaryType != null) {
        allTypes.add(primaryType)
    }

    if (placeTypes != null) {
        allTypes.addAll(placeTypes)
    }

    return when {
        allTypes.any { it == "indoor_playground" || it == "amusement_center" } -> "Indoor"

        allTypes.any { it == "playground" } -> "Outdoor playground"

        allTypes.any { it == "park" || it == "city_park" } -> "Park"

        allTypes.any { it == "library" } -> "Library"

        allTypes.any { it == "book_store" } -> "Book store"

        allTypes.any { it == "cafe" || it == "coffee_shop" } -> "Cafe"

        allTypes.any {
            it == "cultural_center" ||
                    it == "performing_arts_theater" ||
                    it == "opera_house" ||
                    it == "movie_theater" ||
                    it == "bowling_alley" ||
                    it == "skateboard_park" ||
                    it == "ice_skating_rink" ||
                    it == "video_arcade" ||
                    it == "planetarium" ||
                    it == "aquarium" ||
                    it == "zoo" ||
                    it == "swimming_pool"
        } -> "Family activity"

        else -> "Kid-friendly"
    }
}


private fun iconForPlaceType(type: String): ImageVector {
    return when (type) {
        "Park" -> Icons.Default.Park
        "Playground", "Outdoor playground" -> Icons.Default.Castle
        "Indoor", "Indoor fun" -> Icons.Default.Home
        "Cafe", "Kid-friendly cafe" -> Icons.Default.Coffee
        "Library", "Book store", "Children's reading" -> Icons.Default.LocalLibrary
        "Family activity" -> Icons.Default.Event
        else -> Icons.Default.Place
    }
}

private fun formatDistance(distanceMeters: Int): String {
    return if (distanceMeters < 1000) {
        "$distanceMeters m"
    } else {
        String.format("%.1f km", distanceMeters / 1000.0)
    }
}
