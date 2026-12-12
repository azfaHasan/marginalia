package com.example.marginalia.ui.thread

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.marginalia.R
import com.example.marginalia.data.model.CommentGroup
import com.example.marginalia.data.model.ThreadCommentItem
import com.example.marginalia.data.model.ThreadItem
import com.example.marginalia.ui.navigation.NavTabEnum
import com.example.marginalia.ui.theme.*
import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime
import com.example.marginalia.ui.navigation.BottomNavBar

@Composable
fun ThreadDetailScreen(
    threadId: String?,
    viewModel: ThreadViewModel,
    selectedTab: NavTabEnum = NavTabEnum.Thread,
    onTabClick: (NavTabEnum) -> Unit,
    onCloseClick: () -> Unit,
    onEditClick: (String) -> Unit,
    onDeleteSuccess: () -> Unit,
    onRequireLogin: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val thread = remember(threadId, uiState.allThreads) {
        viewModel.getThreadById(threadId)
    }

    var commentInput by remember { mutableStateOf("") }
    var replyingToUsername by remember { mutableStateOf<String?>(null) }
    var showDeleteThreadDialog by remember { mutableStateOf(false) }
    var commentToDelete by remember { mutableStateOf<ThreadCommentItem?>(null) }

    LaunchedEffect(threadId) {
        if (threadId != null) {
            viewModel.loadThreadDetail(threadId)
        }
    }

    LaunchedEffect(uiState.threadDeleted) {
        if (uiState.threadDeleted) {
            viewModel.consumeThreadDeleted()
            onDeleteSuccess()
        }
    }

    val isOwner = thread != null &&
            uiState.currentUserId != null &&
            thread.userId == uiState.currentUserId

    val isFollowing = thread != null && thread.id in uiState.followedThreadIds

    // Dialog konfirmasi hapus thread
    if (showDeleteThreadDialog && thread != null) {
        AlertDialog(
            onDismissRequest = { showDeleteThreadDialog = false },
            containerColor = OffWhiteSurface,
            title = {
                Text(
                    text = "Hapus Thread?",
                    style = MarginaliaTextStyles.Body18Bold,
                    color = DeepNavyText
                )
            },
            text = {
                Text(
                    text = "Thread beserta seluruh komentar di dalamnya akan dihapus secara permanen.",
                    style = MarginaliaTextStyles.Body16Normal,
                    fontSize = 14.sp,
                    color = DarkGray
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteThreadDialog = false
                        viewModel.deleteThread(thread.id)
                    }
                ) {
                    Text(
                        text = "Hapus",
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Bold,
                        color = TertiaryTerracotta
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteThreadDialog = false }) {
                    Text(
                        text = "Batal",
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Medium,
                        color = DarkGray
                    )
                }
            }
        )
    }

    // Dialog konfirmasi hapus komentar
    if (commentToDelete != null && thread != null) {
        AlertDialog(
            onDismissRequest = { commentToDelete = null },
            containerColor = OffWhiteSurface,
            title = {
                Text(
                    text = "Hapus Komentar?",
                    style = MarginaliaTextStyles.Body18Bold,
                    color = DeepNavyText
                )
            },
            text = {
                Text(
                    text = "Komentar ini akan dihapus dari diskusi.",
                    style = MarginaliaTextStyles.Body16Normal,
                    fontSize = 14.sp,
                    color = DarkGray
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val target = commentToDelete
                        commentToDelete = null
                        if (target != null) {
                            viewModel.deleteComment(thread.id, target.id)
                        }
                    }
                ) {
                    Text(
                        text = "Hapus",
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Bold,
                        color = TertiaryTerracotta
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { commentToDelete = null }) {
                    Text(
                        text = "Batal",
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Medium,
                        color = DarkGray
                    )
                }
            }
        )
    }

    Scaffold(
        containerColor = SecondaryCream,
        // =====================================================================
        // BAGIAN ATAS STATIS (FIXED): IKON X + PROFIL PEMBUAT + HAPUS & EDIT
        // =====================================================================
        topBar = {
            ThreadDetailStaticTopBar(
                thread = thread,
                isOwner = isOwner,
                onCloseClick = onCloseClick,
                onDeleteClick = { showDeleteThreadDialog = true },
                onEditClick = { if (thread != null) onEditClick(thread.id) }
            )
        },
        // =====================================================================
        // BAGIAN BAWAH STATIS (FIXED): KOLOM INPUT CHAT + MENU FOOTER
        // =====================================================================
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (thread != null) {
                    CommentInputSection(
                        value = commentInput,
                        onValueChange = { commentInput = it },
                        replyingToUsername = replyingToUsername,
                        onCancelReply = { replyingToUsername = null },
                        isSending = uiState.isSendingComment,
                        onSendClick = {
                            if (uiState.currentUserId == null) {
                                onRequireLogin()
                            } else {
                                viewModel.submitComment(
                                    threadId = thread.id,
                                    rawText = commentInput,
                                    replyToUsername = replyingToUsername
                                )
                                commentInput = ""
                                replyingToUsername = null
                            }
                        }
                    )
                }

                BottomNavBar(selected = selectedTab, onTabClick = onTabClick)
            }
        }
    ) { innerPadding ->
        if (thread == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(color = PrimaryPeach)
                } else {
                    Text(
                        text = "Thread tidak ditemukan.",
                        style = MarginaliaTextStyles.Body16Normal,
                        color = DarkGray
                    )
                }
            }
        } else {
            // =================================================================
            // BAGIAN TENGAH SCROLLABLE (LAZY): TITLE THREAD HINGGA KOLOM DISKUSI
            // =================================================================
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = 24.dp,
                    end = 24.dp,
                    top = 4.dp,
                    bottom = 20.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Title Thread, Deskripsi Lengkap, Metadata Buku/Genre, & Action Pills
                item(key = "thread_content_${thread.id}") {
                    ThreadDetailScrollableContent(
                        thread = thread,
                        isOwner = isOwner,
                        isFollowing = isFollowing,
                        displayedCommentCount = uiState.activeComments.size.takeIf { !uiState.isCommentsLoading }
                            ?: thread.commentCount,
                        onUpvoteClick = {
                            if (uiState.currentUserId == null) onRequireLogin()
                            else viewModel.onVoteClick(thread, 1)
                        },
                        onDownvoteClick = {
                            if (uiState.currentUserId == null) onRequireLogin()
                            else viewModel.onVoteClick(thread, -1)
                        },
                        onFollowClick = {
                            if (uiState.currentUserId == null) onRequireLogin()
                            else viewModel.toggleFollowThread(thread.id)
                        }
                    )
                }

                // 2. Section / Kolom Diskusi
                if (uiState.isCommentsLoading) {
                    item(key = "comments_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = PrimaryPeach)
                        }
                    }
                } else if (uiState.groupedComments.isEmpty()) {
                    item(key = "comments_empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Belum ada komentar. Mulai diskusi di bawah!",
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = DarkGray
                            )
                        }
                    }
                } else {
                    items(
                        items = uiState.groupedComments,
                        key = { it.mainComment.id }
                    ) { group ->
                        CommentThreadFrameCard(
                            group = group,
                            currentUserId = uiState.currentUserId,
                            onReplyClick = { targetUsername ->
                                if (uiState.currentUserId == null) {
                                    onRequireLogin()
                                } else {
                                    replyingToUsername = targetUsername
                                }
                            },
                            onDeleteCommentClick = { targetComment ->
                                commentToDelete = targetComment
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThreadDetailStaticTopBar(
    thread: ThreadItem?,
    isOwner: Boolean,
    onCloseClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onEditClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SecondaryCream)
            .statusBarsPadding()
    ) {
        // Baris 1: Tombol Tutup (X)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onCloseClick,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_close),
                    contentDescription = "Tutup",
                    tint = DeepNavyText,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Baris 2: Profil Pembuat Thread + Tombol Hapus & Edit (khusus pemilik thread)
        if (thread != null) {
            val authorUsername = thread.profiles?.username ?: "pengguna"
            val relativeTime = formatRelativeTime(thread.createdAt)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserAvatarBadge(sizeDp = 36)

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = authorUsername,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = DeepNavyText
                )

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = relativeTime,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = DarkGray
                )

                Spacer(modifier = Modifier.weight(1f))

                if (isOwner) {
                    Text(
                        text = "Hapus",
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = TertiaryTerracotta,
                        modifier = Modifier
                            .clickable { onDeleteClick() }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Edit",
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = DarkGray,
                        modifier = Modifier
                            .clickable { onEditClick() }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ThreadDetailScrollableContent(
    thread: ThreadItem,
    isOwner: Boolean,
    isFollowing: Boolean,
    displayedCommentCount: Int,
    onUpvoteClick: () -> Unit,
    onDownvoteClick: () -> Unit,
    onFollowClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Judul Lengkap Thread
        Text(
            text = thread.title,
            fontFamily = InterFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            color = DarkGray
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Deskripsi / Pembahasan Lengkap Thread
        Text(
            text = thread.body,
            fontFamily = InterFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.5.sp,
            lineHeight = 21.sp,
            color = DeepNavyText
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Metadata Buku & Genre
        val bookTitle = thread.books?.title ?: "-"
        val bookGenre = thread.books?.formattedGenres ?: "-"

        Text(
            text = "Buku: $bookTitle",
            fontFamily = IbmPlexSerifFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            color = PrimaryPeach
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = "Genre: $bookGenre",
            fontFamily = IbmPlexSerifFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            color = PrimaryPeach
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Baris Action Pills: Vote, Komentar, & Ikuti (khusus thread orang lain)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Kapsul Upvote / Downvote
            Surface(
                shape = RoundedCornerShape(50),
                color = OffWhiteSurface,
                border = BorderStroke(1.dp, LightGray.copy(alpha = 0.7f)),
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val upColor = if (thread.userVote == 1) PrimaryPeach else DarkGray
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .border(1.dp, upColor, CircleShape)
                            .clickable { onUpvoteClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_upward),
                            contentDescription = "Upvote",
                            tint = upColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = thread.voteScore.toString(),
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (thread.userVote == -1) TertiaryTerracotta else PrimaryPeach
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    val downColor = if (thread.userVote == -1) TertiaryTerracotta else DarkGray
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .border(1.dp, downColor, CircleShape)
                            .clickable { onDownvoteClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_downward),
                            contentDescription = "Downvote",
                            tint = downColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Kapsul Jumlah Komentar
            Surface(
                shape = RoundedCornerShape(50),
                color = OffWhiteSurface,
                border = BorderStroke(1.dp, LightGray.copy(alpha = 0.7f)),
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_forum),
                        contentDescription = "Komentar",
                        tint = DeepNavyText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = displayedCommentCount.toString(),
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = DeepNavyText
                    )
                }
            }

            // Tombol Ikuti (HANYA jika thread milik orang lain)
            if (!isOwner) {
                Spacer(modifier = Modifier.width(10.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isFollowing) PrimaryPeach else OffWhiteSurface,
                    border = if (isFollowing) null else BorderStroke(1.dp, LightGray.copy(alpha = 0.7f)),
                    shadowElevation = 1.dp,
                    modifier = Modifier.clickable { onFollowClick() }
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isFollowing) "Mengikuti" else "Ikuti",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (isFollowing) OffWhiteSurface else DeepNavyText
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun CommentThreadFrameCard(
    group: CommentGroup,
    currentUserId: String?,
    onReplyClick: (String) -> Unit,
    onDeleteCommentClick: (ThreadCommentItem) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = OffWhiteSurface,
        border = BorderStroke(1.dp, PrimaryPeach),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SingleCommentBlock(
                comment = group.mainComment,
                isCommentOwner = currentUserId != null && group.mainComment.userId == currentUserId,
                onReplyClick = onReplyClick,
                onDeleteClick = { onDeleteCommentClick(group.mainComment) }
            )

            group.replies.forEach { reply ->
                SingleCommentBlock(
                    comment = reply,
                    isCommentOwner = currentUserId != null && reply.userId == currentUserId,
                    onReplyClick = onReplyClick,
                    onDeleteClick = { onDeleteCommentClick(reply) }
                )
            }
        }
    }
}

@Composable
private fun SingleCommentBlock(
    comment: ThreadCommentItem,
    isCommentOwner: Boolean,
    onReplyClick: (String) -> Unit,
    onDeleteClick: () -> Unit
) {
    val username = comment.profiles?.username ?: "pengguna"
    val relativeTime = formatRelativeTime(comment.createdAt)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UserAvatarBadge(sizeDp = 30)

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = username,
                fontFamily = InterFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = DeepNavyText
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = relativeTime,
                fontFamily = InterFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = DarkGray
            )

            Spacer(modifier = Modifier.weight(1f))

            if (isCommentOwner) {
                Text(
                    text = "Hapus",
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = TertiaryTerracotta,
                    modifier = Modifier
                        .clickable { onDeleteClick() }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = formatMentionAnnotatedText(comment.content),
            fontFamily = InterFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.5.sp,
            lineHeight = 19.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .clickable { onReplyClick(username) }
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_reply),
                contentDescription = "Balas",
                tint = DarkGray,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Balas",
                fontFamily = InterFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = DarkGray
            )
        }
    }
}

@Composable
private fun CommentInputSection(
    value: String,
    onValueChange: (String) -> Unit,
    replyingToUsername: String?,
    onCancelReply: () -> Unit,
    isSending: Boolean,
    onSendClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SecondaryCream)
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        if (!replyingToUsername.isNullOrBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp, start = 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = DarkGray)) {
                            append("Membalas ")
                        }
                        withStyle(SpanStyle(color = PrimaryPeach, fontWeight = FontWeight.Bold)) {
                            append("@$replyingToUsername")
                        }
                    },
                    fontFamily = InterFamily,
                    fontSize = 12.sp
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_close),
                    contentDescription = "Batal Balas",
                    tint = DarkGray,
                    modifier = Modifier
                        .size(16.dp)
                        .clickable { onCancelReply() }
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = OffWhiteSurface,
            border = BorderStroke(1.dp, LightGray),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_forum),
                    contentDescription = null,
                    tint = LightGray,
                    modifier = Modifier.size(22.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = "ketik sesuatu di sini ...",
                            style = MarginaliaTextStyles.Body16Normal,
                            color = LightGray
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        maxLines = 4,
                        textStyle = MarginaliaTextStyles.Body16Normal.copy(
                            fontSize = 15.sp,
                            color = DeepNavyText
                        ),
                        cursorBrush = SolidColor(TertiaryTerracotta),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (value.isNotBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    if (isSending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = PrimaryPeach,
                            strokeWidth = 2.dp
                        )
                    } else {
                        IconButton(
                            onClick = onSendClick,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_send),
                                contentDescription = "Kirim Komentar",
                                tint = PrimaryPeach,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserAvatarBadge(sizeDp: Int) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(LightGray.copy(alpha = 0.45f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_person_outline),
            contentDescription = null,
            tint = OffWhiteSurface,
            modifier = Modifier.size((sizeDp * 0.65f).dp)
        )
    }
}

private fun formatMentionAnnotatedText(text: String) = buildAnnotatedString {
    val tokens = text.split(" ")
    tokens.forEachIndexed { index, token ->
        if (token.startsWith("@") && token.length > 1) {
            withStyle(
                SpanStyle(
                    color = PrimaryPeach,
                    fontWeight = FontWeight.Medium
                )
            ) {
                append(token)
            }
        } else {
            withStyle(
                SpanStyle(
                    color = DeepNavyText,
                    fontWeight = FontWeight.Medium
                )
            ) {
                append(token)
            }
        }
        if (index < tokens.lastIndex) append(" ")
    }
}

private fun formatRelativeTime(isoTimestamp: String?): String {
    if (isoTimestamp.isNullOrBlank()) return ""
    return runCatching {
        val created = OffsetDateTime.parse(isoTimestamp).toInstant()
        val now = Instant.now()
        val duration = Duration.between(created, now)
        val minutes = duration.toMinutes()
        val hours = duration.toHours()
        val days = duration.toDays()

        when {
            minutes < 1 -> "baru saja"
            minutes < 60 -> "$minutes m"
            hours < 24 -> "$hours hr"
            else -> "$days d"
        }
    }.getOrDefault("")
}