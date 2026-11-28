package com.muzammil.jarvis.feature.automation

import com.muzammil.jarvis.core.database.entities.WorkflowActionEntity
import com.muzammil.jarvis.core.database.entities.WorkflowEntity
import com.muzammil.jarvis.core.database.entities.WorkflowRunEntity
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

enum class WorkflowActionType(val id: String) {
    VOLUME("volume"),
    OPEN_APP("open_app"),
    OPEN_URL("open_url"),
    DELAY("delay"),
    SPEAK("speak"),
    DND("dnd"),
    TIMER_NOTE("timer_note");

    companion object {
        fun fromId(id: String): WorkflowActionType? = entries.firstOrNull { it.id == id }
    }
}

data class ActionPayload(
    val percent: Int? = null,
    val app: String? = null,
    val url: String? = null,
    val millis: Long? = null,
    val text: String? = null,
    val enabled: Boolean? = null,
    val label: String? = null,
)

data class WorkflowDetail(
    val workflow: WorkflowEntity,
    val actions: List<WorkflowActionEntity>,
)

data class AutomationUiState(
    val workflows: List<WorkflowEntity> = emptyList(),
    val selected: WorkflowDetail? = null,
    val runs: List<WorkflowRunEntity> = emptyList(),
    val running: Boolean = false,
    val message: String = "",
    val draftName: String = "",
    val draftTrigger: String = "",
)

object WorkflowJson {
    private val json = Json { ignoreUnknownKeys = true }

    fun encode(payload: ActionPayload): String = buildJsonObject {
        payload.percent?.let { put("percent", it) }
        payload.app?.let { put("app", it) }
        payload.url?.let { put("url", it) }
        payload.millis?.let { put("millis", it) }
        payload.text?.let { put("text", it) }
        payload.enabled?.let { put("enabled", it) }
        payload.label?.let { put("label", it) }
    }.toString()

    fun decode(raw: String): ActionPayload = try {
        val obj = json.parseToJsonElement(raw) as? JsonObject ?: return ActionPayload()
        ActionPayload(
            percent = obj["percent"]?.jsonPrimitive?.intOrNull,
            app = obj["app"]?.jsonPrimitive?.contentOrNull,
            url = obj["url"]?.jsonPrimitive?.contentOrNull,
            millis = obj["millis"]?.jsonPrimitive?.longOrNull,
            text = obj["text"]?.jsonPrimitive?.contentOrNull,
            enabled = obj["enabled"]?.jsonPrimitive?.booleanOrNull,
            label = obj["label"]?.jsonPrimitive?.contentOrNull,
        )
    } catch (_: Throwable) {
        ActionPayload()
    }
}
