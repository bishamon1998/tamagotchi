package com.tamagotchi.pet;

/** Why coins were credited or debited; stored in the coin ledger. */
enum CoinReason {
    CARE,
    DAILY_BONUS,
    TREAT,
    DECOR,
    /** Seeds bought for the garden. */
    SEEDS,
    /** One more bed in the garden. */
    BED,
    /** A flower or vegetable from the garden sold at the market. */
    FLOWERS,
    /** Coins a tester added to their own wallet with the tester tools. */
    TESTER
}
