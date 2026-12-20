package vn.id.tozydev.tusu.data.db.media

import androidx.room3.Dao
import androidx.room3.DaoReturnTypeConverters
import androidx.room3.paging.PagingSourceDaoReturnTypeConverter

@Dao @DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class) abstract class MediaDao {}
