package com.tennistracker.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class MatchStore(private val context: Context) {
    private val file = File(context.filesDir, "tennis_matches.json")

    fun load(): List<MatchRecord> {
        if (!file.exists()) return emptyList()
        return try {
            val arr = JSONArray(file.readText())
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val ratingsObj = o.optJSONObject("ratings") ?: JSONObject()
                val ratings = Skill.entries.associateWith { s ->
                    ratingsObj.optInt(s.name, 5).coerceIn(1, 10)
                }
                MatchRecord(
                    id = o.optString("id"),
                    timestamp = o.optLong("timestamp"),
                    opponent = o.optString("opponent", "Opponent"),
                    set1You = o.optInt("set1You"),
                    set1Opp = o.optInt("set1Opp"),
                    set2You = o.optInt("set2You"),
                    set2Opp = o.optInt("set2Opp"),
                    mtbYou = if (o.has("mtbYou") && !o.isNull("mtbYou")) o.optInt("mtbYou") else null,
                    mtbOpp = if (o.has("mtbOpp") && !o.isNull("mtbOpp")) o.optInt("mtbOpp") else null,
                    ratings = ratings,
                    note = o.optString("note", "")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun save(matches: List<MatchRecord>) {
        try {
            val arr = JSONArray()
            matches.forEach { m ->
                val o = JSONObject()
                o.put("id", m.id)
                o.put("timestamp", m.timestamp)
                o.put("opponent", m.opponent)
                o.put("set1You", m.set1You)
                o.put("set1Opp", m.set1Opp)
                o.put("set2You", m.set2You)
                o.put("set2Opp", m.set2Opp)
                if (m.mtbYou != null) o.put("mtbYou", m.mtbYou) else o.put("mtbYou", JSONObject.NULL)
                if (m.mtbOpp != null) o.put("mtbOpp", m.mtbOpp) else o.put("mtbOpp", JSONObject.NULL)
                val r = JSONObject()
                m.ratings.forEach { (k, v) -> r.put(k.name, v) }
                o.put("ratings", r)
                o.put("note", m.note)
                arr.put(o)
            }
            file.writeText(arr.toString())
        } catch (_: Exception) {
        }
    }
}
