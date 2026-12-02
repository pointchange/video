package com.pointchange.samplevideo.database.subTitle

object SubTitleRepository {
    lateinit var subTitleDao: SubTitleDao
    fun init(dao: SubTitleDao) {
        subTitleDao = dao
    }
}