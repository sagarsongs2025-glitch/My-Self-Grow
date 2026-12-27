package com.example.data

import org.json.JSONArray
import org.json.JSONObject

object BackupSerializer {

    /**
     * Exports all entries and non-secret settings in a JSON schema compatible
     * with both the native app and the original web prototype (`mbs_v1`).
     */
    fun exportJson(entries: Map<String, DailyEntry>, settings: UserSettings): String {
        val entriesObj = JSONObject()
        entries.toSortedMap().forEach { (date, e) ->
            val obj = JSONObject()
            obj.put("loa", JSONObject().apply {
                put("q", JSONArray(e.loaQ.take(6)))
                put("journal", e.loaJournal)
                put("touched", e.loaTouched)
            })
            obj.put("fear", JSONObject().apply {
                put("what", e.fearWhat)
                put("reality", e.fearReality)
                put("avoid", e.fearAvoid)
                put("uncomf", e.fearUncomf)
                put("worry", e.fearWorry)
                put("rating", e.fearRating)
                put("faced", e.fearFaced)
                put("touched", e.fearTouched)
            })
            obj.put("mind", JSONObject().apply {
                put("q", JSONArray(e.mindQ.take(5)))
                put("rating", e.mindRating)
                put("touched", e.mindTouched)
            })
            obj.put("learn", JSONObject().apply {
                put("learnings", JSONArray(e.learnings))
                put("achievements", JSONArray(e.achievements))
                put("skill", e.learnSkill)
                put("task", e.learnTask)
                put("big", e.learnBig)
                put("mlearn", e.learnMistakeLesson)
                put("goal", e.learnGoal)
            })
            obj.put("grat", JSONObject().apply {
                put("g1", e.grat1)
                put("g2", e.grat2)
                put("g3", e.grat3)
                put("person", e.gratPerson)
                put("granted", e.gratGranted)
                put("moment", e.gratMoment)
                put("why", e.gratWhy)
            })
            obj.put("diary", JSONObject().apply {
                put("how", e.diaryHow)
                put("best", e.diaryBest)
                put("self", e.diarySelf)
                put("intent", e.diaryIntent)
                put("free", e.diaryFree)
                put("updatedAt", e.diaryUpdatedAt)
            })
            entriesObj.put(date, obj)
        }

        val settingsObj = JSONObject().apply {
            put("lang", settings.lang)
            put("morningTime", settings.morningTime)
            put("afternoonTime", settings.afternoonTime)
            put("nightTime", settings.nightTime)
        }

        return JSONObject().apply {
            put("entries", entriesObj)
            put("settings", settingsObj)
        }.toString(2)
    }

    fun exportCsv(entries: Map<String, DailyEntry>): String {
        val sb = StringBuilder("Date,Total,LOA,Fear,Mind,Learn,Grat,Diary\n")
        entries.toSortedMap().forEach { (date, entry) ->
            val s = entry.calculateScore()
            sb.append("$date,${s.total},${s.loa},${s.fear},${s.mind},${s.learn},${s.grat},${s.diary}\n")
        }
        return sb.toString()
    }

    fun parseBackupJson(rawJson: String): Pair<List<DailyEntry>, String?> {
        val root = JSONObject(rawJson)
        val entriesObj = root.optJSONObject("entries")
            ?: throw IllegalArgumentException("Missing 'entries' object in backup file.")
        val dateRegex = Regex("""^\d{4}-\d{2}-\d{2}$""")
        val list = mutableListOf<DailyEntry>()

        val keys = entriesObj.keys()
        while (keys.hasNext()) {
            val date = keys.next()
            if (!dateRegex.matches(date)) continue
            val item = entriesObj.optJSONObject(date) ?: continue
            val loa = item.optJSONObject("loa")
            val fear = item.optJSONObject("fear")
            val mind = item.optJSONObject("mind")
            val learn = item.optJSONObject("learn")
            val grat = item.optJSONObject("grat")
            val diary = item.optJSONObject("diary")

            list += DailyEntry(
                date = date,
                loaQ = readInts(loa?.optJSONArray("q"), 6),
                loaJournal = loa?.optString("journal", "") ?: "",
                loaTouched = loa?.optBoolean("touched", false) ?: false,
                fearWhat = fear?.optString("what", "") ?: "",
                fearReality = fear?.optString("reality", "") ?: "",
                fearAvoid = fear?.optString("avoid", "") ?: "",
                fearUncomf = fear?.optString("uncomf", "") ?: "",
                fearWorry = fear?.optString("worry", "") ?: "",
                fearRating = (fear?.optInt("rating", 5) ?: 5).coerceIn(1, 10),
                fearFaced = fear?.optString("faced", "") ?: "",
                fearTouched = fear?.optBoolean("touched", false) ?: false,
                mindQ = readInts(mind?.optJSONArray("q"), 5),
                mindRating = (mind?.optInt("rating", 5) ?: 5).coerceIn(1, 10),
                mindTouched = mind?.optBoolean("touched", false) ?: false,
                learnings = readStrings(learn?.optJSONArray("learnings")),
                achievements = readStrings(learn?.optJSONArray("achievements")),
                learnSkill = learn?.optString("skill", "") ?: "",
                learnTask = learn?.optString("task", "") ?: "",
                learnBig = learn?.optString("big", "") ?: "",
                learnMistakeLesson = learn?.optString("mlearn", "") ?: "",
                learnGoal = learn?.optString("goal", "") ?: "",
                grat1 = grat?.optString("g1", "") ?: "",
                grat2 = grat?.optString("g2", "") ?: "",
                grat3 = grat?.optString("g3", "") ?: "",
                gratPerson = grat?.optString("person", "") ?: "",
                gratGranted = grat?.optString("granted", "") ?: "",
                gratMoment = grat?.optString("moment", "") ?: "",
                gratWhy = grat?.optString("why", "") ?: "",
                diaryHow = diary?.optString("how", "") ?: "",
                diaryBest = diary?.optString("best", "") ?: "",
                diarySelf = diary?.optString("self", "") ?: "",
                diaryIntent = diary?.optString("intent", "") ?: "",
                diaryFree = diary?.optString("free", "") ?: "",
                diaryUpdatedAt = diary?.optString("updatedAt", "") ?: "",
            )
        }
        val lang = root.optJSONObject("settings")?.optString("lang", "")?.takeIf { it == "hi" || it == "en" }
        return list to lang
    }

    private fun readInts(arr: JSONArray?, size: Int): List<Int> {
        if (arr == null) return List(size) { 5 }
        return List(size) { i -> if (i < arr.length()) arr.optInt(i, 5).coerceIn(1, 10) else 5 }
    }

    private fun readStrings(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val s = arr.optString(i, "").trim()
                if (s.isNotEmpty()) add(s)
            }
        }
    }
}
