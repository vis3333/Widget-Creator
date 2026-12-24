package com.example.data

import android.content.Context
import com.example.model.ChatMessage
import com.example.model.SavedWidget
import com.example.model.WidgetSpec
import com.example.model.WidgetSpecCodec
import com.example.model.WidgetTemplates
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WidgetRepository(private val context: Context) {

    private val dao = AppDatabase.getInstance(context).widgetDao()
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val allWidgets: Flow<List<SavedWidget>> = dao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun ensureSeeded() {
        if (prefs.getBoolean(KEY_SEEDED, false)) return
        if (dao.count() == 0) {
            val now = System.currentTimeMillis()
            WidgetTemplates.starterVault.forEachIndexed { idx, tpl ->
                dao.insert(
                    WidgetEntity(
                        name = tpl.name,
                        category = tpl.category,
                        specJson = WidgetSpecCodec.encode(tpl.spec),
                        chatHistoryJson = WidgetSpecCodec.encodeChat(
                            listOf(
                                ChatMessage(
                                    id = "seed_$idx",
                                    isUser = false,
                                    text = "Starter template ready. Describe any tweak below, adjust blocks in Visual, or edit live JSON in Code.",
                                    timestamp = now - (idx * 60_000L)
                                )
                            )
                        ),
                        isFavorite = idx == 0,
                        createdAt = now - (idx * 60_000L),
                        updatedAt = now - (idx * 60_000L)
                    )
                )
            }
        }
        prefs.edit().putBoolean(KEY_SEEDED, true).apply()
    }

    suspend fun getById(id: Long): SavedWidget? = dao.getById(id)?.toDomain()

    suspend fun getAllOnce(): List<SavedWidget> = dao.getAllOnce().map { it.toDomain() }

    suspend fun save(
        name: String,
        spec: WidgetSpec,
        chatHistory: List<ChatMessage>,
        existingId: Long = 0L,
        isFavorite: Boolean = false
    ): Long {
        val now = System.currentTimeMillis()
        val entity = WidgetEntity(
            id = existingId,
            name = name.ifBlank { spec.title },
            category = spec.category,
            specJson = WidgetSpecCodec.encode(spec),
            chatHistoryJson = WidgetSpecCodec.encodeChat(chatHistory),
            isFavorite = isFavorite,
            createdAt = if (existingId > 0L) (dao.getById(existingId)?.createdAt ?: now) else now,
            updatedAt = now
        )
        return if (existingId > 0L) {
            dao.update(entity)
            cacheSpecForWidget(existingId, spec)
            existingId
        } else {
            val newId = dao.insert(entity)
            cacheSpecForWidget(newId, spec)
            newId
        }
    }

    suspend fun toggleFavorite(widget: SavedWidget) {
        dao.update(
            WidgetEntity(
                id = widget.id,
                name = widget.name,
                category = widget.category,
                specJson = WidgetSpecCodec.encode(widget.spec),
                chatHistoryJson = WidgetSpecCodec.encodeChat(widget.chatHistory),
                isFavorite = !widget.isFavorite,
                createdAt = widget.createdAt,
                updatedAt = widget.updatedAt
            )
        )
    }

    suspend fun duplicate(widget: SavedWidget): Long {
        return save(
            name = "${widget.name} Copy",
            spec = widget.spec.copy(title = widget.spec.title),
            chatHistory = widget.chatHistory,
            existingId = 0L,
            isFavorite = false
        )
    }

    suspend fun incrementCounterForWidget(widgetId: Long): SavedWidget? {
        val existing = getById(widgetId) ?: return null
        val updatedSpec = existing.spec.copy(
            counterValue = (existing.spec.counterValue + 1).coerceAtMost(99999)
        )
        save(
            name = existing.name,
            spec = updatedSpec,
            chatHistory = existing.chatHistory,
            existingId = existing.id,
            isFavorite = existing.isFavorite
        )
        return existing.copy(spec = updatedSpec)
    }

    suspend fun delete(id: Long) {
        dao.deleteById(id)
        prefs.edit().remove("spec_cache_$id").apply()
    }

    // Synchronous SharedPreferences mapping so AppWidgetProvider renders smoothly on cold wake
    fun bindAppWidget(appWidgetId: Int, savedWidgetId: Long, spec: WidgetSpec) {
        prefs.edit()
            .putLong("binding_$appWidgetId", savedWidgetId)
            .putString("spec_cache_$savedWidgetId", WidgetSpecCodec.encode(spec, pretty = false))
            .apply()
    }

    fun getBoundWidgetId(appWidgetId: Int): Long = prefs.getLong("binding_$appWidgetId", -1L)

    fun unbindAppWidget(appWidgetId: Int) {
        prefs.edit().remove("binding_$appWidgetId").apply()
    }

    fun cacheSpecForWidget(savedWidgetId: Long, spec: WidgetSpec) {
        prefs.edit()
            .putString("spec_cache_$savedWidgetId", WidgetSpecCodec.encode(spec, pretty = false))
            .apply()
    }

    fun getCachedSpec(savedWidgetId: Long): WidgetSpec? {
        val raw = prefs.getString("spec_cache_$savedWidgetId", null) ?: return null
        return WidgetSpecCodec.decode(raw).value
    }

    fun getDarkThemeEnabled(): Boolean = prefs.getBoolean(KEY_DARK_THEME, true)

    fun setDarkThemeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_THEME, enabled).apply()
    }

    fun getFavoriteTemplateIds(): Set<String> =
        prefs.getStringSet(KEY_FAV_TEMPLATES, emptySet())?.toSet() ?: emptySet()

    fun toggleFavoriteTemplate(templateId: String): Set<String> {
        val next = getFavoriteTemplateIds().toMutableSet()
        if (!next.add(templateId)) next.remove(templateId)
        prefs.edit().putStringSet(KEY_FAV_TEMPLATES, next).apply()
        return next
    }

    fun getRecentTemplateIds(): List<String> {
        val raw = prefs.getString(KEY_RECENT_TEMPLATES, "").orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split(",").filter { it.isNotBlank() }
    }

    fun recordRecentTemplate(templateId: String): List<String> {
        val next = (listOf(templateId) + getRecentTemplateIds().filterNot { it == templateId }).take(8)
        prefs.edit().putString(KEY_RECENT_TEMPLATES, next.joinToString(",")).apply()
        return next
    }

    private fun WidgetEntity.toDomain(): SavedWidget = SavedWidget(
        id = id,
        name = name,
        category = category,
        spec = WidgetSpecCodec.decode(specJson).value ?: WidgetSpec(title = name, category = category),
        chatHistory = WidgetSpecCodec.decodeChat(chatHistoryJson),
        isFavorite = isFavorite,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    companion object {
        private const val PREFS_NAME = "widgetforge_prefs"
        private const val KEY_SEEDED = "starter_seeded_v1"
        private const val KEY_DARK_THEME = "dark_theme_enabled"
        private const val KEY_FAV_TEMPLATES = "fav_template_ids"
        private const val KEY_RECENT_TEMPLATES = "recent_template_ids"
    }
}
