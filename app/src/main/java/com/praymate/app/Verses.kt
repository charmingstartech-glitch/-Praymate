package com.praymate.app

import java.util.Calendar
import kotlin.random.Random

data class Verse(val ref: String, val text: String, val prayer: String)

object Verses {
    val ALL = listOf(
        Verse("Philippians 4:6", "Be careful for nothing; but in every thing by prayer and supplication with thanksgiving let your requests be made known unto God.", "Hand God one worry you are carrying today, and thank Him for something in the same breath."),
        Verse("Psalm 119:105", "Thy word is a lamp unto my feet, and a light unto my path.", "Ask God to light up the next step you are unsure about."),
        Verse("Proverbs 3:5-6", "Trust in the LORD with all thine heart; and lean not unto thine own understanding. In all thy ways acknowledge him, and he shall direct thy paths.", "Surrender one decision to God and ask Him to direct your path."),
        Verse("Isaiah 41:10", "Fear thou not; for I am with thee: be not dismayed; for I am thy God: I will strengthen thee; yea, I will help thee; yea, I will uphold thee with the right hand of my righteousness.", "Pray for courage over whatever is making you afraid right now."),
        Verse("Joshua 1:9", "Have not I commanded thee? Be strong and of a good courage; be not afraid, neither be thou dismayed: for the LORD thy God is with thee whithersoever thou goest.", "Ask God for strength and a steady heart for today's challenges."),
        Verse("Matthew 6:33", "But seek ye first the kingdom of God, and his righteousness; and all these things shall be added unto you.", "Put God first in your day, and pray over your top priority."),
        Verse("Psalm 46:10", "Be still, and know that I am God.", "Sit in silence for one minute and let God quiet your mind."),
        Verse("John 3:16", "For God so loved the world, that he gave his only begotten Son, that whosoever believeth in him should not perish, but have everlasting life.", "Thank God for His love, and pray for someone who needs to know it."),
        Verse("Romans 8:28", "And we know that all things work together for good to them that love God, to them who are the called according to his purpose.", "Trust God with a situation that doesn't make sense yet."),
        Verse("Psalm 23:1", "The LORD is my shepherd; I shall not want.", "Thank God for providing everything you truly need."),
        Verse("Matthew 11:28", "Come unto me, all ye that labour and are heavy laden, and I will give you rest.", "Bring your tiredness to Jesus and ask Him for real rest."),
        Verse("Jeremiah 29:11", "For I know the thoughts that I think toward you, saith the LORD, thoughts of peace, and not of evil, to give you an expected end.", "Pray for hope about your future, and for God's plans to be done in your life."),
        Verse("Psalm 27:1", "The LORD is my light and my salvation; whom shall I fear? the LORD is the strength of my life; of whom shall I be afraid?", "Ask God to replace your fear with confidence in Him."),
        Verse("1 Thessalonians 5:16-18", "Rejoice evermore. Pray without ceasing. In every thing give thanks: for this is the will of God in Christ Jesus concerning you.", "Name three things you are thankful for and thank God out loud."),
        Verse("Romans 12:2", "And be not conformed to this world: but be ye transformed by the renewing of your mind, that ye may prove what is that good, and acceptable, and perfect, will of God.", "Ask God to renew your mind and shape your thoughts today."),
        Verse("Psalm 51:10", "Create in me a clean heart, O God; and renew a right spirit within me.", "Ask God for a clean heart and a fresh start."),
        Verse("2 Timothy 1:7", "For God hath not given us the spirit of fear; but of power, and of love, and of a sound mind.", "Pray for power, love and a clear mind in place of fear."),
        Verse("Hebrews 11:1", "Now faith is the substance of things hoped for, the evidence of things not seen.", "Ask God to grow your faith in something you cannot see yet."),
        Verse("Psalm 121:1-2", "I will lift up mine eyes unto the hills, from whence cometh my help. My help cometh from the LORD, which made heaven and earth.", "Look to God for help with the thing you cannot fix on your own."),
        Verse("Matthew 5:8", "Blessed are the pure in heart: for they shall see God.", "Ask God to purify your heart and your motives."),
        Verse("James 4:8", "Draw nigh to God, and he will draw nigh to you.", "Take a step toward God right now, and He promises to meet you."),
        Verse("Colossians 3:2", "Set your affection on things above, not on things on the earth.", "Ask God to turn your attention from distractions to what lasts forever."),
        Verse("Psalm 19:14", "Let the words of my mouth, and the meditation of my heart, be acceptable in thy sight, O LORD, my strength, and my redeemer.", "Pray that your words and thoughts today would please God."),
        Verse("Lamentations 3:22-23", "It is of the LORD's mercies that we are not consumed, because his compassions fail not. They are new every morning: great is thy faithfulness.", "Thank God for fresh mercy this morning, whatever yesterday held."),
        Verse("Isaiah 40:31", "But they that wait upon the LORD shall renew their strength; they shall mount up with wings as eagles; they shall run, and not be weary; and they shall walk, and not faint.", "Ask God to renew your strength if you are weary."),
        Verse("Psalm 37:4", "Delight thyself also in the LORD; and he shall give thee the desires of thine heart.", "Ask God to shape your desires so they match His."),
        Verse("Proverbs 4:23", "Keep thy heart with all diligence; for out of it are the issues of life.", "Ask God to help you guard your heart from what harms it."),
        Verse("Matthew 7:7", "Ask, and it shall be given you; seek, and ye shall find; knock, and it shall be opened unto you.", "Ask God boldly for something you have been hesitating to pray about."),
        Verse("1 Peter 5:7", "Casting all your care upon him; for he careth for you.", "Cast one specific care on God and leave it with Him."),
        Verse("Psalm 119:11", "Thy word have I hid in mine heart, that I might not sin against thee.", "Ask God to help you remember His word when temptation comes."),
        Verse("John 14:27", "Peace I leave with you, my peace I give unto you: not as the world giveth, give I unto you. Let not your heart be troubled, neither let it be afraid.", "Receive God's peace and pray for someone who is anxious.")
    )

    fun today(): Verse {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return ALL[day % ALL.size]
    }

    fun random(): Verse = ALL[Random.nextInt(ALL.size)]
}
