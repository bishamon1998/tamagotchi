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
    /** The greenhouse. */
    GREENHOUSE,
    /** A trellis or a bag of compost from the market. */
    SUPPLIES,
    /** A flower, vegetable, mushroom or berry sold at the market. */
    FLOWERS,
    /** Coins a tester added to their own wallet with the tester tools. */
    TESTER
}
