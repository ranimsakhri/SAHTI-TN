package tn.sahti.mobile.adapters

import tn.sahti.mobile.models.CreateRecipeDto
import tn.sahti.mobile.models.RecipeCardModel

/** Maps API recipe records into the compact model consumed by Compose recipe cards. */
object RecipeCardAdapter {
    fun toCardModels(recipes: List<CreateRecipeDto>): List<RecipeCardModel> = recipes.map { recipe ->
        RecipeCardModel(
            id = recipe.id,
            name = recipe.name,
            category = recipe.category,
            description = recipe.description,
            ingredients = recipe.ingredients,
            instructions = recipe.instructions,
            prepMinutes = recipe.prepMinutes,
            imageUrl = recipe.imageUrl,
        )
    }

    /** Public starter recipes stay available to standard accounts when the admin catalogue is empty/offline. */
    val starterRecipes = listOf(
        seed(-1, "Ojja aux légumes & œufs", "Plat", "Tomates mijotées, poivrons et œufs, avec juste ce qu’il faut d’huile d’olive.", "Tomates · poivrons · œufs · ail · épices", 25, 340, "Faire revenir l’ail, les tomates et les poivrons avec les épices. Laisser mijoter, ajouter les œufs et cuire jusqu’à la consistance souhaitée."),
        seed(-2, "Lablabi tout doux", "Plat", "Pois chiches, cumin et citron dans une version équilibrée et généreuse en fibres.", "Pois chiches · pain complet · cumin · citron", 35, 390, "Réchauffer les pois chiches dans leur bouillon avec le cumin. Servir sur du pain complet avec du citron."),
        seed(-3, "Couscous aux légumes", "Plat", "Semoule complète et légumes de saison pour un repas familial complet.", "Semoule complète · courge · carotte · pois chiches", 50, 465, "Cuire les légumes et les pois chiches dans le bouillon. Préparer la semoule à part puis servir avec les légumes."),
        seed(-4, "Slata mechouia fraîche", "Entrée", "Légumes grillés, herbes fraîches et un filet d’huile d’olive.", "Poivrons · tomates · ail · huile d’olive", 30, 185, "Griller les légumes, retirer la peau, les hacher puis assaisonner avec ail et huile d’olive."),
        seed(-5, "Brik au thon au four", "Entrée", "Une feuille malsouka dorée au four plutôt que frite.", "Malsouka · thon · œuf · persil · câpres", 25, 285, "Garnir la feuille de malsouka, la plier et cuire au four jusqu’à ce qu’elle soit dorée."),
        seed(-6, "Chorba frik maison", "Entrée", "Une soupe au blé vert concassé et aux herbes.", "Frik · tomate · céleri · coriandre", 40, 260, "Faire revenir la tomate et les herbes, ajouter le frik et l’eau puis laisser cuire jusqu’à ce qu’il soit tendre."),
        seed(-7, "Chakchouka du matin", "Petit-déjeuner", "Un petit-déjeuner salé et coloré, accompagné de pain complet.", "Œufs · tomate · poivron · pain complet", 20, 310, "Mijoter les tomates et poivrons. Casser les œufs dans la poêle et couvrir jusqu’à cuisson."),
        seed(-8, "Yaourt, dattes & bsissa", "Petit-déjeuner", "Une pause nourrissante avec yaourt nature, bsissa et quelques dattes.", "Yaourt nature · bsissa · dattes · amandes", 5, 245, "Mélanger la bsissa au yaourt, garnir de dattes finement coupées et de quelques amandes."),
        seed(-9, "Couscous doux aux légumes", "Enfants", "Une version familiale aux légumes fondants, à adapter à l’âge de l’enfant.", "Semoule · carotte · courgette · pois chiches · huile d’olive", 40, null, "Cuire les légumes jusqu’à ce qu’ils soient fondants. Servir avec la semoule et adapter la texture à l’enfant."),
        seed(-10, "Ojja douce aux œufs", "Enfants", "Tomate et poivron doux, sans piment, avec un œuf.", "Tomates · poivron doux · œuf · pain", 25, null, "Faire mijoter la tomate et le poivron doux, ajouter l’œuf et cuire complètement."),
        seed(-11, "Crème de bsissa au yaourt", "Enfants", "Une collation onctueuse à la texture facile à adapter.", "Bsissa · yaourt nature · dattes finement coupées", 5, null, "Mélanger la bsissa avec le yaourt et ajouter les dattes finement coupées."),
    )

    private fun seed(id: Long, name: String, category: String, description: String, ingredients: String, minutes: Int, calories: Int?, instructions: String) =
        RecipeCardModel(id, name, category, description, ingredients, instructions, minutes, null, calories)
}
