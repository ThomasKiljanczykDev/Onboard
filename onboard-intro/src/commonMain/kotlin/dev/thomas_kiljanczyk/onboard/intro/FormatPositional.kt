package dev.thomas_kiljanczyk.onboard.intro

private val PositionalArgument = Regex("""%(\d+)\$[ds]""")

/** Fills `%1$d`-style placeholders, the only format the string resources use. */
internal fun String.formatPositional(vararg args: Any): String =
    PositionalArgument.replace(this) { args[it.groupValues[1].toInt() - 1].toString() }
