package cn.bit101.android.features.user

import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import cn.bit101.android.data.school.LibCatalogLogic

/**
 * 图书馆「馆藏找书」全屏检索弹窗。
 *
 * 数据来自图书馆 LSP 公开检索接口（`libsearch.bit.edu.cn`），只读查询，
 * 不触发预约/续借。册次位置默认折叠，点开单本时才懒加载该书册次明细。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibCatalogSearchDialog(
    onClose: () -> Unit,
) {
    val vm: LibCatalogViewModel = hiltViewModel()
    val query by vm.query.collectAsState()
    val fieldCode by vm.fieldCode.collectAsState()
    val ui by vm.ui.collectAsState()
    val expanded by vm.expanded.collectAsState()
    val copies by vm.copies.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val doSearch: () -> Unit = {
        focusManager.clearFocus()
        keyboardController?.hide()
        vm.search()
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("馆藏找书") },
                        navigationIcon = {
                            IconButton(onClick = onClose) {
                                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "返回")
                            }
                        },
                    )
                },
            ) { padding ->
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = vm::onQueryChange,
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { doSearch() }),
                            placeholder = {
                                Text(LibCatalogLogic.FIELDS.firstOrNull { it.first == fieldCode }?.second?.let { "输入$it" } ?: "输入关键词")
                            },
                        )
                        Button(onClick = doSearch) { Text("搜索") }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LibCatalogLogic.FIELDS.forEach { (code, label) ->
                            FilterChip(
                                selected = fieldCode == code,
                                onClick = { vm.onFieldChange(code) },
                                label = { Text(label) },
                            )
                        }
                    }

                    Text(
                        text = "数据来自图书馆馆藏检索（公开书目）；点单本书可查看每个馆/架位的具体册次。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    when (val s = ui) {
                        LibCatalogViewModel.SearchUi.Idle -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                                Text("输入关键词点「搜索」开始查询", modifier = Modifier.padding(top = 32.dp))
                            }
                        }
                        LibCatalogViewModel.SearchUi.Loading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 32.dp)) {
                                    CircularProgressIndicator()
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("检索中…")
                                }
                            }
                        }
                        is LibCatalogViewModel.SearchUi.Error -> {
                            Column(modifier = Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(s.message, color = MaterialTheme.colorScheme.error)
                                OutlinedButton(onClick = doSearch) { Text("重试") }
                            }
                        }
                        is LibCatalogViewModel.SearchUi.Result -> {
                            Text("共找到 ${s.data.numFound} 条记录（最多显示前 ${s.data.books.size} 条）", style = MaterialTheme.typography.labelLarge)
                            if (s.data.books.isEmpty()) {
                                Text("没有找到相关馆藏，换个关键词试试", modifier = Modifier.padding(vertical = 12.dp))
                            }
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                                items(s.data.books, key = { it.recordId }) { book ->
                                    val isOpen = book.recordId in expanded
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Column(
                                                modifier = Modifier.fillMaxWidth().clickable { vm.toggleBook(book.recordId) },
                                                verticalArrangement = Arrangement.spacedBy(3.dp),
                                            ) {
                                                Text(book.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                                if (book.author.isNotBlank()) Text("作者：${book.author}", style = MaterialTheme.typography.bodySmall)
                                                val meta = listOfNotNull(
                                                    book.publisher.takeIf { it.isNotBlank() },
                                                    book.publishYear.takeIf { it.isNotBlank() },
                                                ).joinToString(" · ")
                                                if (meta.isNotBlank()) Text(meta, style = MaterialTheme.typography.bodySmall)
                                                if (book.isbn.isNotBlank()) Text("ISBN：${book.isbn}", style = MaterialTheme.typography.bodySmall)
                                                Text(
                                                    text = "索书号：${book.callNo.ifBlank { "—" }}  ·  馆藏共 ${book.physicalCount} 册  ·  ${if (isOpen) "收起明细 ▲" else "查看各册位置与在架状态 ▼"}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary,
                                                )
                                            }

                                            if (isOpen) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                when (val c = copies[book.recordId]) {
                                                    null, is LibCatalogViewModel.CopiesUi.Loading -> Text("正在获取各册位置…", style = MaterialTheme.typography.bodySmall)
                                                    is LibCatalogViewModel.CopiesUi.Failed -> Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    ) {
                                                        Text(c.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                                        OutlinedButton(onClick = { vm.loadCopies(book.recordId) }) { Text("重试") }
                                                    }
                                                    is LibCatalogViewModel.CopiesUi.Ok -> {
                                                        if (c.items.isEmpty()) {
                                                            Text("未查询到单册馆藏明细", style = MaterialTheme.typography.bodySmall)
                                                        }
                                                        c.items.forEach { item ->
                                                            val locLabel = if (item.locationName == item.curLocationName || item.curLocationName.isBlank()) {
                                                                item.locationName
                                                            } else {
                                                                "${item.locationName}（当前在：${item.curLocationName}）"
                                                            }
                                                            Column(modifier = Modifier.padding(vertical = 2.dp)) {
                                                                Text("• ${item.statusLabel}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                                                Text("  馆藏位置：${locLabel.ifBlank { "—" }}", style = MaterialTheme.typography.labelSmall)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
