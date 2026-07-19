package com.example.data

import kotlinx.coroutines.flow.Flow

class ScanRepository(private val scanDao: ScanDao) {
    val allScans: Flow<List<ScanRecord>> = scanDao.getAllScans()

    suspend fun insertScan(scan: ScanRecord): Long {
        return scanDao.insertScan(scan)
    }

    suspend fun deleteScanById(id: Int) {
        scanDao.deleteScanById(id)
    }

    suspend fun clearAll() {
        scanDao.clearAll()
    }
}
