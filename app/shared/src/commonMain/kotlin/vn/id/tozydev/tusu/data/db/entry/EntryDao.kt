package vn.id.tozydev.tusu.data.db.entry

import androidx.room3.Dao
import androidx.room3.DaoReturnTypeConverters
import androidx.room3.paging.PagingSourceDaoReturnTypeConverter

@Dao @DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class) abstract class EntryDao {}
