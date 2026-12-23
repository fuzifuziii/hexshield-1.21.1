package com.defaulteugene.hexshield.casting.actions

import at.petrak.hexcasting.api.casting.*
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.ListIota

object OpMultipleModifyInPlace : ConstMediaAction {
    override val argc = 3

    override fun execute(args: List<Iota>, ctx: CastingEnvironment): List<Iota> {
        val list = args.getList(0, argc).toList()
        val index = args.getPositiveIntUnder(1, list.size, argc)
        val arg3 = args[2]

        val iotas: List<Iota> = if (arg3 is ListIota) arg3.list.toList() else listOf(arg3)

        val leftSide = list.subList(0, index)
        val rightSide = list.subList(index + 1, list.size)

        val result: ArrayList<Iota> = ArrayList()
        result.addAll(leftSide)
        result.addAll(iotas)
        result.addAll(rightSide)

        return result.asActionResult
    }
}
