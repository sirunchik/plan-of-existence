package com.poe.app.data

import com.google.gson.Gson
import com.poe.app.data.db.AppDatabase
import com.poe.app.data.model.PlanEntity
import com.poe.app.data.model.PlanResult
import com.poe.app.data.prefs.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlanRepository(private val db: AppDatabase) {

    private val gson = Gson()

    fun observePlan(): Flow<PlanResult?> = db.planDao().observePlan().map { entity ->
        entity?.let { parse(it.json) }
    }

    suspend fun currentPlan(): PlanResult? = db.planDao().getPlan()?.let { parse(it.json) }

    suspend fun generateAndSave(settings: UserSettings, planner: com.poe.app.planner.Planner): PlanResult {
        val plan = planner.generate(settings)
        db.planDao().save(PlanEntity(json = gson.toJson(plan), createdAt = plan.createdAt))
        return plan
    }

    suspend fun clear() = db.planDao().clear()

    private fun parse(json: String): PlanResult? = try {
        gson.fromJson(json, PlanResult::class.java)
    } catch (e: Exception) {
        null
    }
}
