package com.poe.app.data.model

/**
 * Кухонное оборудование. В данных рецептов поля «инструменты» нет,
 * поэтому требования определяем эвристически по тексту шагов и названия.
 */
data class Equipment(val id: String, val label: String, val keywords: List<String>)

val EQUIPMENT_CATALOG = listOf(
    Equipment("oven", "Духовка", listOf("духовк", "запеките", "запекайте", "противен", "выпекайте", "выпеките", "запекан")),
    Equipment("blender", "Блендер", listOf("блендер")),
    Equipment("mixer", "Миксер", listOf("миксер")),
    Equipment("multicooker", "Мультиварка", listOf("мультивар")),
    Equipment("steamer", "Пароварка", listOf("паровар")),
    Equipment("grater", "Тёрка", listOf("тёрк", "терк", "натрите", "натереть")),
    Equipment("whisk", "Венчик", listOf("венчик")),
    Equipment("grill", "Гриль", listOf("гриль")),
    Equipment("baking_form", "Форма для запекания", listOf("в форму", "форму смаз", "смазать форму", "форму для запекания", "выпекать в")),
    Equipment("food_processor", "Кухонный комбайн", listOf("комбайн")),
    Equipment("juicer", "Соковыжималка", listOf("соковыжималк")),
    Equipment("toaster", "Тостер", listOf("тостер")),
    Equipment("microwave", "Микроволновка", listOf("микроволнов", "свч")),
    Equipment("air_fryer", "Аэрогриль", listOf("аэрогрил")),
    Equipment("pressure_cooker", "Скороварка", listOf("скоровар")),
    Equipment("electric_grill", "Электрогриль", listOf("электрогрил")),
    Equipment("rice_cooker", "Рисоварка", listOf("рисоварк")),
    Equipment("waffle_maker", "Вафельница", listOf("вафельниц"))
)

/** Базовый набор, который есть почти на каждой кухне (выбран по умолчанию). */
val DEFAULT_EQUIPMENT: Set<String> = setOf("oven", "grater", "whisk", "baking_form")

/** Какое оборудование нужно для рецепта (по ключевым словам в шагах и названии). */
fun requiredEquipment(recipe: RecipeEntity): Set<String> {
    val text = (recipe.name + " " + recipe.steps).lowercase()
    return EQUIPMENT_CATALOG
        .filter { eq -> eq.keywords.any { kw -> text.contains(kw) } }
        .map { it.id }
        .toSet()
}

fun equipmentLabel(id: String): String =
    EQUIPMENT_CATALOG.firstOrNull { it.id == id }?.label ?: id
