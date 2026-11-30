package com.equilibra.app.fakes

import com.equilibra.app.data.local.dao.BalanceWheelDao
import com.equilibra.app.data.local.dao.DayItemDao
import com.equilibra.app.data.local.dao.DecisionDao
import com.equilibra.app.data.local.dao.FindingDao
import com.equilibra.app.data.local.dao.ProfileDao
import com.equilibra.app.data.local.dao.TaskDao
import com.equilibra.app.data.local.entity.DayItemEntity
import com.equilibra.app.data.local.entity.DecisionEntity
import com.equilibra.app.data.local.entity.FindingEntity
import com.equilibra.app.data.local.entity.ProfileEntity
import com.equilibra.app.data.local.entity.TaskEntity
import com.equilibra.app.data.local.entity.WheelScoreEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

// In-memory DAOs for the unit tests. They keep the rows in a MutableStateFlow, so a read
// Flow sends the new list after every write, the same way Room does. The repositories and
// ViewModels are the real ones; only the database is replaced, so the tests run on the
// computer in milliseconds, without a phone.

class FakeTaskDao(
    vararg start: TaskEntity,
) : TaskDao {
    val rows = MutableStateFlow(start.toList())
    private var nextId = (start.maxOfOrNull { it.id } ?: 0) + 1

    override fun observeAll(): Flow<List<TaskEntity>> = rows.map { list -> list.sortedWith(compareBy({ it.position }, { it.id })) }

    override suspend fun maxPosition(): Int? = rows.value.maxOfOrNull { it.position }

    override suspend fun insert(task: TaskEntity): Long {
        val saved = task.copy(id = nextId++)
        rows.value += saved
        return saved.id
    }

    override suspend fun update(task: TaskEntity) {
        rows.value = rows.value.map { if (it.id == task.id) task else it }
    }

    override suspend fun updateAll(tasks: List<TaskEntity>) = tasks.forEach { update(it) }

    override suspend fun delete(task: TaskEntity) {
        rows.value = rows.value.filter { it.id != task.id }
    }
}

class FakeFindingDao(
    vararg start: FindingEntity,
) : FindingDao {
    val rows = MutableStateFlow(start.toList())
    private var nextId = (start.maxOfOrNull { it.id } ?: 0) + 1

    override fun observeAll(): Flow<List<FindingEntity>> = rows.map { list -> list.sortedByDescending { it.id } }

    override suspend fun getById(id: Long): FindingEntity? = rows.value.firstOrNull { it.id == id }

    override suspend fun insert(finding: FindingEntity): Long {
        val saved = finding.copy(id = nextId++)
        rows.value += saved
        return saved.id
    }

    override suspend fun update(finding: FindingEntity) {
        rows.value = rows.value.map { if (it.id == finding.id) finding else it }
    }

    override suspend fun delete(finding: FindingEntity) {
        rows.value = rows.value.filter { it.id != finding.id }
    }
}

class FakeDecisionDao(
    vararg start: DecisionEntity,
) : DecisionDao {
    val rows = MutableStateFlow(start.toList())
    private var nextId = (start.maxOfOrNull { it.id } ?: 0) + 1

    override fun observeAll(): Flow<List<DecisionEntity>> = rows.map { list -> list.sortedByDescending { it.startDate } }

    override suspend fun getById(id: Long): DecisionEntity? = rows.value.firstOrNull { it.id == id }

    override suspend fun insert(decision: DecisionEntity): Long {
        val saved = decision.copy(id = nextId++)
        rows.value += saved
        return saved.id
    }

    override suspend fun update(decision: DecisionEntity) {
        rows.value = rows.value.map { if (it.id == decision.id) decision else it }
    }

    override suspend fun delete(decision: DecisionEntity) {
        rows.value = rows.value.filter { it.id != decision.id }
    }
}

class FakeProfileDao(
    start: ProfileEntity? = null,
) : ProfileDao {
    val row = MutableStateFlow(start)

    override fun observe(): Flow<ProfileEntity?> = row

    override suspend fun upsert(profile: ProfileEntity) {
        row.value = profile
    }
}

class FakeWheelDao(
    vararg start: WheelScoreEntity,
) : BalanceWheelDao {
    val rows = MutableStateFlow(start.toList())

    override fun observeScores(): Flow<List<WheelScoreEntity>> = rows

    override suspend fun saveScores(scores: List<WheelScoreEntity>) {
        rows.value = rows.value.filter { old -> scores.none { it.sector == old.sector } } + scores
    }
}

class FakeDayItemDao(
    vararg start: DayItemEntity,
) : DayItemDao {
    val rows = MutableStateFlow(start.toList())
    private var nextId = (start.maxOfOrNull { it.id } ?: 0) + 1

    override fun observeAll(): Flow<List<DayItemEntity>> = rows

    override suspend fun insert(item: DayItemEntity): Long {
        val saved = item.copy(id = nextId++)
        rows.value += saved
        return saved.id
    }

    override suspend fun update(item: DayItemEntity) {
        rows.value = rows.value.map { if (it.id == item.id) item else it }
    }

    override suspend fun delete(item: DayItemEntity) {
        rows.value = rows.value.filter { it.id != item.id }
    }
}
