package com.kuroshelf.app.domain.model

enum class ProductCategory(val displayName: String) {
    CLEANSER("Cleanser"),
    TONER("Toner"),
    SERUM("Serum"),
    MOISTURIZER("Moisturizer"),
    SPF("SPF"),
    TREATMENT("Treatment"),
    MASK("Mask"),
    OTHER("Other")
}

enum class ProductStatus(val displayName: String) {
    UNOPENED("Unopened"),
    ACTIVE("Active"),
    EXPIRING_SOON("Expiring Soon"),
    EXPIRED("Expired"),
    FINISHED("Finished")
}

enum class RoutinePeriod(val displayName: String) {
    AM("AM"),
    PM("PM")
}

enum class WishlistType(val displayName: String) {
    TO_TRY("To-Try"),
    REPURCHASE("Repurchase")
}

enum class WishlistPriority(val displayName: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High")
}

enum class MascotState {
    IDLE_LOUNGE,
    AM_COMPLETE,
    PM_SHEET_MASK,
    EXPIRY_ALERT,
    EMPTY_CURIOUS,
    BOTTLE_FINISHED,
    WISHLIST_DREAMING
}
