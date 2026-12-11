package com.sunkar.relatfinder.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sunkar.relatfinder.data.FirebaseRepository
import com.sunkar.relatfinder.model.PostResponse
import com.sunkar.relatfinder.model.SearchPost
import kotlinx.coroutines.launch

@Composable
fun FeedScreen(
    posts: List<SearchPost>,
    selectedCategory: String,
    searchQuery: String,
    onCategorySelect: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenCreate: () -> Unit,
    onOpenAbout: () -> Unit,
    onSendResponse: (SearchPost, String, (String?) -> Unit) -> Unit,
    onLogout: () -> Unit,
    repository: FirebaseRepository = remember { FirebaseRepository() }
) {
    val categories = listOf("Все", "Игры", "Учёба", "Проекты")
    var selectedPostForReply by remember { mutableStateOf<SearchPost?>(null) }
    var replyText by remember { mutableStateOf("") }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    var selectedPostForResponses by remember { mutableStateOf<SearchPost?>(null) }
    var responsesList by remember { mutableStateOf<List<PostResponse>>(emptyList()) }
    var isLoadingResponses by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val filteredPosts = posts.filter { post ->
        val matchesCategory = selectedCategory == "Все" ||
                post.category.equals(selectedCategory, ignoreCase = true)
        val matchesQuery = searchQuery.isBlank() ||
                post.title.contains(searchQuery, ignoreCase = true) ||
                post.description.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesQuery
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "RelatFinder",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Поиск",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onOpenAbout) { Text("О приложении") }
                    TextButton(onClick = onLogout) { Text("Выйти") }
                }
            }

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                label = { Text("Поиск по запросу или описанию") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { onCategorySelect(cat) },
                        label = { Text(cat, fontWeight = FontWeight.Medium) },
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            statusMsg?.let { msg ->
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = onOpenCreate,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "+ Создать анкету / запрос",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredPosts, key = { it.id }) { post ->
                    PostCardItem(
                        post = post,
                        onReplyClick = {
                            selectedPostForReply = post
                            replyText = ""
                        },
                        onResponsesClick = {
                            selectedPostForResponses = post
                            isLoadingResponses = true
                            responsesList = emptyList()
                            coroutineScope.launch {
                                repository.getResponsesForPost(post.id)
                                    .onSuccess { responsesList = it }
                                isLoadingResponses = false
                            }
                        }
                    )
                }
            }
        }
    }

    selectedPostForReply?.let { targetPost ->
        AlertDialog(
            onDismissRequest = { selectedPostForReply = null },
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Отклик на: ${targetPost.title}",
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                OutlinedTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    label = { Text("Ваше сообщение") },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSendResponse(targetPost, replyText) { err ->
                            statusMsg = err ?: "Отклик отправлен!"
                            selectedPostForReply = null
                        }
                    },
                    enabled = replyText.isNotBlank(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Отправить")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedPostForReply = null }) {
                    Text("Отмена")
                }
            }
        )
    }

    selectedPostForResponses?.let { targetPost ->
        AlertDialog(
            onDismissRequest = { selectedPostForResponses = null },
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Отклики: ${targetPost.title}",
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                when {
                    isLoadingResponses -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Text("Загрузка...")
                        }
                    }
                    responsesList.isEmpty() -> {
                        Text(
                            text = "Откликов пока нет",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    else -> {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            responsesList.forEach { item ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = item.senderEmail,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = item.message,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedPostForResponses = null }) {
                    Text("Закрыть")
                }
            }
        )
    }
}

@Composable
private fun PostCardItem(
    post: SearchPost,
    onReplyClick: () -> Unit,
    onResponsesClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryBadge(category = post.category)
                FormatBadge(format = post.format)
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = post.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = post.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Автор: ${post.authorEmail}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onReplyClick,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Откликнуться")
                }

                OutlinedButton(
                    onClick = onResponsesClick,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Отклики")
                }
            }
        }
    }
}

@Composable
private fun CategoryBadge(category: String) {
    val (bgColor, textColor) = when (category.lowercase()) {
        "игры" -> Color(0xFFEDE7F6) to Color(0xFF4A148C)
        "учёба", "учеба" -> Color(0xFFE3F2FD) to Color(0xFF0D47A1)
        "проекты" -> Color(0xFFE0F2F1) to Color(0xFF004D40)
        else -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor
    ) {
        Text(
            text = category,
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun FormatBadge(format: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Text(
            text = format,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun CreatePostScreen(
    onBack: () -> Unit,
    onSubmit: (String, String, String, String, (String?) -> Unit) -> Unit
) {
    val categories = listOf("Игры", "Учёба", "Проекты")
    val formats = listOf("Онлайн", "Офлайн")

    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(categories.first()) }
    var format by remember { mutableStateOf(formats.first()) }
    var description by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Новая публикация",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it; errorMsg = null },
                label = { Text("Заголовок (например, Ищу напарника)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Категория",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Формат",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    formats.forEach { fmt ->
                        FilterChip(
                            selected = format == fmt,
                            onClick = { format = fmt },
                            label = { Text(fmt) },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it; errorMsg = null },
                label = { Text("Описание требований и контактов") },
                minLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            errorMsg?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.weight(1f))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Назад")
                }
                Button(
                    onClick = {
                        onSubmit(title, category, format, description) { err ->
                            if (err == null) onBack() else errorMsg = err
                        }
                    },
                    enabled = title.isNotBlank() && description.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Опубликовать")
                }
            }
        }
    }
}