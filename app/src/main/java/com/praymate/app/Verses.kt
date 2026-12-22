package com.praymate.app

import android.content.Context
import java.util.Calendar

class Verse(
    val ref: String,
    val text: String,
    val prayer: String,
    val book: Int,
    val chapter: Int,
    val first: Int
)

class CuratedEntry(val book: Int, val chapter: Int, val from: Int, val to: Int, val prayer: String)

/** Hand-picked passages with a short prayer point. The wording comes from the Bible texts. */
object Verses {

    private val RAW: List<String> = listOf(
        "Philippians 4:6-7|Hand God one worry you are carrying today, and thank Him for something in the same breath.",
        "Psalm 119:105|Ask God to light up the next step you are unsure about.",
        "Proverbs 3:5-6|Surrender one decision to God and ask Him to direct your path.",
        "Isaiah 41:10|Pray for courage over whatever is making you afraid right now.",
        "Joshua 1:9|Ask God for strength and a steady heart for today's challenges.",
        "Matthew 6:33|Put God first in your day, and pray over your top priority.",
        "Psalm 46:10|Sit in silence for one minute and let God quiet your mind.",
        "John 3:16|Thank God for His love, and pray for someone who needs to know it.",
        "Romans 8:28|Trust God with a situation that doesn't make sense yet.",
        "Psalm 23:1-3|Thank God for providing everything you truly need.",
        "Matthew 11:28-30|Bring your tiredness to Jesus and ask Him for real rest.",
        "Jeremiah 29:11|Pray for hope about your future, and for God's plans to be done in your life.",
        "Psalm 27:1|Ask God to replace your fear with confidence in Him.",
        "1 Thessalonians 5:16-18|Name three things you are thankful for and thank God out loud.",
        "Romans 12:2|Ask God to renew your mind and shape your thoughts today.",
        "Psalm 51:10|Ask God for a clean heart and a fresh start.",
        "1 Peter 5:7|Cast one specific care on God and leave it with Him.",
        "Psalm 119:11|Ask God to help you remember His word when temptation comes.",
        "John 14:27|Receive God's peace and pray for someone who is anxious.",
        "Psalm 121:1-2|Remember where your help comes from and ask Him for it.",
        "Isaiah 40:31|Wait on the Lord and ask Him to renew your strength.",
        "Romans 8:38-39|Thank God that nothing can separate you from His love.",
        "2 Corinthians 12:9|Bring your weakness to God and ask for His strength in it.",
        "Galatians 5:22-23|Ask the Spirit to grow one fruit in you today: love, joy, peace or patience.",
        "Ephesians 2:8-9|Thank God for grace that you could never earn.",
        "Hebrews 11:1|Ask God to make your faith firm about something you cannot yet see.",
        "Hebrews 4:16|Approach God boldly with the thing you have been holding back.",
        "James 1:5|Ask God for wisdom about a choice in front of you.",
        "James 4:8|Draw near to God and ask Him to draw near to you.",
        "1 John 1:9|Confess anything weighing on you and receive His forgiveness.",
        "Psalm 34:8|Taste and see: thank God for one way He has been good to you this week.",
        "Psalm 37:4-5|Commit your plans for today to the Lord and ask Him to guide them.",
        "Proverbs 16:3|Commit your work to God and ask Him to establish your plans.",
        "Proverbs 18:10|Run to God as your safe place and name what you need protection from.",
        "Isaiah 26:3|Ask God to keep your mind steady and fixed on Him.",
        "Isaiah 43:2|Thank God for walking with you through a hard season.",
        "Lamentations 3:22-23|Thank God for fresh mercy this morning.",
        "Micah 6:8|Ask God to help you act justly, love mercy and walk humbly today.",
        "Matthew 5:16|Pray that your life would point someone toward God today.",
        "Matthew 7:7-8|Ask God plainly for something you have been hesitant to bring to Him.",
        "Matthew 28:19-20|Thank Jesus that He is with you always, and pray for someone far from Him.",
        "Mark 11:24|Pray with faith over one request today.",
        "Luke 1:37|Bring God a situation that looks impossible.",
        "John 1:12|Thank God that you can be called His child.",
        "John 8:12|Ask Jesus to light up an area of your life that feels dark.",
        "John 10:10|Thank Jesus for the full life He offers and ask Him to lead you into it.",
        "John 14:6|Thank Jesus for being the way to the Father and ask Him to keep you close.",
        "John 15:5|Ask to stay close to Jesus, because apart from Him you can do nothing.",
        "John 16:33|Take courage: bring Jesus your troubles and receive His peace.",
        "Acts 1:8|Ask the Holy Spirit for power to be a witness where you are.",
        "Romans 5:8|Thank God that He loved you before you ever loved Him.",
        "Romans 6:23|Thank God for the free gift of eternal life.",
        "Romans 8:1|Receive God's freedom from condemnation and let go of guilt.",
        "Romans 10:9-10|Confess your faith in Jesus again and thank Him for saving you.",
        "Romans 15:13|Ask God to fill you with joy, peace and hope today.",
        "1 Corinthians 10:13|Ask God to show you the way out of a temptation you face.",
        "1 Corinthians 13:4-7|Ask God to help you love someone patiently and kindly today.",
        "1 Corinthians 15:58|Ask God for strength to keep going in the work He has given you.",
        "2 Corinthians 5:7|Pray for faith to trust Him even when you cannot see the way.",
        "2 Corinthians 5:17|Thank God that in Christ you are made new.",
        "Galatians 2:20|Ask Jesus to live His life through you today.",
        "Galatians 6:9|Ask God for strength not to give up doing good.",
        "Ephesians 3:20-21|Praise God who can do more than you can ask or imagine.",
        "Ephesians 4:32|Ask God to help you forgive someone as He forgave you.",
        "Ephesians 6:10-11|Ask God to strengthen you and clothe you in His armour today.",
        "Philippians 1:6|Thank God that He finishes what He starts in you.",
        "Philippians 4:13|Ask Christ for the strength to face what is ahead of you.",
        "Philippians 4:8|Ask God to help you think on what is true, good and lovely.",
        "Colossians 3:23|Offer your work today to God and ask Him to help you do it well.",
        "Colossians 3:2|Ask God to set your mind on things above, not on distractions.",
        "2 Timothy 1:7|Ask God to replace fear with power, love and a sound mind.",
        "2 Timothy 3:16-17|Thank God for His word and ask Him to teach you through it today.",
        "Hebrews 12:1-2|Lay aside one weight and keep your eyes on Jesus.",
        "Hebrews 13:5-6|Thank God that He will never leave you or forsake you.",
        "James 1:2-3|Ask God for patience in a trial you are facing.",
        "1 Peter 3:15|Ask God to make you ready to share the hope you have.",
        "1 John 4:18|Ask God's perfect love to cast out a fear you carry.",
        "1 John 4:19|Thank God that He loved you first, and love someone back today.",
        "Revelation 3:20|Open the door of your heart to Jesus and invite Him in.",
        "Revelation 21:4|Thank God for the promise that He will wipe away every tear.",
        "Genesis 1:1|Praise God, the Creator of everything you see today.",
        "Exodus 14:14|Pray for stillness while God fights a battle for you.",
        "Deuteronomy 31:6|Ask God for courage, because He goes with you.",
        "Numbers 6:24-26|Receive this blessing and pray it over someone you love.",
        "1 Samuel 16:7|Ask God to search your heart and make it right before Him.",
        "2 Chronicles 7:14|Humble yourself, pray, and ask God to heal your land.",
        "Nehemiah 8:10|Let the joy of the Lord be your strength today.",
        "Job 19:25|Thank God that your Redeemer lives.",
        "Psalm 1:1-3|Ask God to plant you like a tree by water, rooted in His word.",
        "Psalm 19:14|Ask God to make your words and thoughts pleasing to Him.",
        "Psalm 30:5|Hold on in the night, because joy comes in the morning.",
        "Psalm 34:18|Thank God that He is close to the broken-hearted, and pray for someone who is hurting.",
        "Psalm 62:1-2|Rest your soul in God alone and tell Him what you need.",
        "Psalm 91:1-2|Rest in God's shelter and name what you need protecting.",
        "Psalm 100:4-5|Enter His gates with thanks and give Him praise for His goodness.",
        "Psalm 103:1-2|Bless the Lord and list some of His benefits to you.",
        "Psalm 107:1|Give thanks to the Lord for His steady love.",
        "Psalm 118:24|Thank God for today and rejoice in it.",
        "Psalm 139:13-14|Thank God that you are wonderfully made, and speak kindly about yourself.",
        "Psalm 143:8|Ask God to guide you in the way you should go today.",
        "Proverbs 4:23|Ask God to help you guard your heart above all else.",
        "Proverbs 27:17|Thank God for a friend who sharpens you and pray for them.",
        "Ecclesiastes 3:1|Trust God with timing in a situation you want to rush.",
        "Isaiah 9:6|Praise Jesus by His names: Wonderful Counsellor, Prince of Peace.",
        "Isaiah 53:5|Thank Jesus for taking your wounds and bringing healing.",
        "Isaiah 55:8-9|Trust that God's thoughts are higher than yours in a confusing situation.",
        "Jeremiah 33:3|Call on God and ask Him to show you something you do not yet know.",
        "Zephaniah 3:17|Thank God that He delights in you and sings over you.",
        "Habakkuk 3:17-18|Choose to rejoice in the Lord even if things are lacking.",
        "Matthew 6:9-10|Pray the opening of the Lord's Prayer slowly and mean each word.",
        "Matthew 6:34|Leave tomorrow's worries with God and focus on today.",
        "Matthew 22:37-39|Ask God to help you love Him and your neighbour more.",
        "Luke 18:1|Pray about one thing today without giving up.",
        "Luke 22:42|Surrender your will to God's in one area of your life."
    )

    val ENTRIES: List<CuratedEntry> by lazy {
        val out = ArrayList<CuratedEntry>()
        for (raw in RAW) {
            val i = raw.indexOf('|')
            if (i < 0) continue
            val r = Refs.parse(raw.substring(0, i)) ?: continue
            if (r.from < 1) continue
            out.add(CuratedEntry(r.book, r.chapter, r.from, r.to, raw.substring(i + 1)))
        }
        out
    }

    val size: Int get() = ENTRIES.size

    fun get(c: Context, index: Int): Verse {
        val e = ENTRIES[((index % ENTRIES.size) + ENTRIES.size) % ENTRIES.size]
        val tr = Store.translation(c)
        return Verse(
            Bible.refText(e.book, e.chapter, e.from, e.to),
            Bible.passage(c, tr, e.book, e.chapter, e.from, e.to),
            e.prayer, e.book, e.chapter, e.from
        )
    }

    /** The same verse all day, a new one tomorrow. */
    fun today(c: Context): Verse {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return get(c, day % ENTRIES.size)
    }

    /** A verse for the prayer screen: never the same one twice in a day until all are used. */
    fun next(c: Context): Verse = get(c, Store.pickVerseIndex(c, ENTRIES.size))
}
