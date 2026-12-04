package com.poe.app

import android.app.Application
import com.poe.app.data.db.AppDatabase
import com.poe.app.data.db.AssetSeeder
import com.poe.app.data.PlanRepository
import com.poe.app.data.prefs.UserPrefs
import com.poe.app.data.price.PriceSource
import com.poe.app.data.price.PriceUpdater
import com.poe.app.data.price.RemotePriceSource
import com.poe.app.data.price.PriceUpdateWorker
import com.poe.app.data.web.RussianFoodSite
import com.poe.app.data.web.WebRecipeRepository
import com.poe.app.planner.Planner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(app: PoeApp) {
    val db: AppDatabase = AppDatabase.get(app)
    val prefs: UserPrefs = UserPrefs(app)
    val planner: Planner = Planner(db)
    val plans: PlanRepository = PlanRepository(db)
    val priceSource: PriceSource = RemotePriceSource()
    val priceUpdater: PriceUpdater = PriceUpdater(priceSource, app)
    val webRecipes: WebRecipeRepository = WebRecipeRepository(listOf(RussianFoodSite()))
    val seeder: AssetSeeder = AssetSeeder(app, db)
}

class PoeApp : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            // Загрузка встроенного снапшота БД при первом запуске
            container.seeder.seedIfEmpty()
        }
        // Автообновление цен: раз в 7 дней + один раз после установки
        PriceUpdateWorker.schedulePeriodic(this)
        PriceUpdateWorker.scheduleInitial(this)
    }
}
