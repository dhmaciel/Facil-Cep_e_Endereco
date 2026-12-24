package com.example.worlo.cep_mvp.ui.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.worlo.cep_mvp.R
import com.example.worlo.cep_mvp.data.db.SearchHistory

enum class SearchListMode {
    Recent,
    Favorites
}

@Composable
fun SearchHistoryListSection(
    selectedListMode: SearchListMode,
    favorites: List<SearchHistory>,
    recentSearches: List<SearchHistory>,
    onHistoryClick: (SearchHistory) -> Unit,
    onDeleteHistory: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    when (selectedListMode) {
        SearchListMode.Recent -> HistoryListSection(
            title = stringResource(R.string.titulo_buscas_recentes),
            searches = recentSearches,
            onSearchClick = onHistoryClick,
            onDeleteClick = onDeleteHistory,
            itemContent = { search, onClick, onDeleteClick ->
                RecentSearchCard(
                    search = search,
                    onClick = onClick,
                    onDeleteClick = onDeleteClick
                )
            },
            modifier = modifier
        )

        SearchListMode.Favorites -> HistoryListSection(
            title = stringResource(R.string.titulo_favoritos),
            searches = favorites,
            onSearchClick = onHistoryClick,
            onDeleteClick = onDeleteHistory,
            itemContent = { search, onClick, onDeleteClick ->
                FavoriteCard(
                    search = search,
                    onClick = onClick,
                    onDeleteClick = onDeleteClick
                )
            },
            modifier = modifier
        )
    }
}

@Composable
private fun HistoryListSection(
    title: String,
    searches: List<SearchHistory>,
    onSearchClick: (SearchHistory) -> Unit,
    onDeleteClick: (Long) -> Unit,
    itemContent: @Composable (SearchHistory, () -> Unit, () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    if (searches.isEmpty()) return
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (searches.isNotEmpty()) {
                    Text(
                        text = "Ver todos (${searches.size})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF00B16A)
                    )
                }
            }
        }

        items(searches) { search ->
            itemContent(
                search,
                { onSearchClick(search) },
                { onDeleteClick(search.id) }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

/**
 * Composable to display recent searches (non-scrollable, used in old implementation)
 */
@Composable
fun RecentSearchesSection(
    searches: List<SearchHistory>,
    onSearchClick: (SearchHistory) -> Unit,
    onDeleteClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    if (searches.isEmpty()) return
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = stringResource(R.string.titulo_buscas_recentes),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        
        searches.forEach { search ->
            RecentSearchCard(
                search = search,
                onClick = { onSearchClick(search) },
                onDeleteClick = { onDeleteClick(search.id) }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

/**
 * Scrollable recent searches section using LazyColumn
 */
@Composable
fun RecentSearchesScrollableSection(
    searches: List<SearchHistory>,
    onSearchClick: (SearchHistory) -> Unit,
    onDeleteClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    if (searches.isEmpty()) return
    
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.titulo_buscas_recentes),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        
        items(searches) { search ->
            RecentSearchCard(
                search = search,
                onClick = { onSearchClick(search) },
                onDeleteClick = { onDeleteClick(search.id) }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

/**
 * Card for a single recent search item matching mockup
 */
@Composable
fun RecentSearchCard(
    search: SearchHistory,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = search.primaryText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = search.secondaryText,
                    fontSize = 13.sp,
                    color = Color(0xFF757F8C),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.remover),
                    tint = Color(0xFF757F8C)
                )
            }
        }
    }
}

/**
 * Card for a favorite item matching mockup
 */
@Composable
fun FavoriteCard(
    search: SearchHistory,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Filled Green Star Icon
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = Color(0xFF00B16A),
                modifier = Modifier.size(20.dp)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = search.primaryText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = search.secondaryText,
                    fontSize = 13.sp,
                    color = Color(0xFF757F8C),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            
            // Delete button (X)
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.remover),
                    tint = Color(0xFF757F8C)
                )
            }
        }
    }
}
