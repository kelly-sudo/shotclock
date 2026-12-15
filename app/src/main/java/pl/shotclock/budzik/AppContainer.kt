package pl.shotclock.budzik

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import pl.shotclock.budzik.alarm.AlarmScheduler
import pl.shotclock.budzik.alarm.AndroidAlarmScheduler
import pl.shotclock.budzik.alarm.RingController
import pl.shotclock.budzik.data.AlarmRepository
import pl.shotclock.budzik.data.AppDatabase
import pl.shotclock.budzik.data.RequiredObject
import pl.shotclock.budzik.data.SettingsRepository
import pl.shotclock.budzik.data.WakeEventRepository
import pl.shotclock.budzik.ml.FakeObjectClassifier
import pl.shotclock.budzik.ml.ModelInfo
import pl.shotclock.budzik.ml.ModelLabels
import pl.shotclock.budzik.ml.ObjectClassifier
import pl.shotclock.budzik.ml.TfliteObjectClassifier

/**
 * Jedno miejsce, w którym tworzymy obiekty potrzebne w całej aplikacji
 * (ręczne wstrzykiwanie zależności, bez Hilta). Każdy obiekt powstaje tu tylko raz.
 */
class AppContainer(context: Context) {
    private val database = AppDatabase.create(context)
    private val alarmScheduler: AlarmScheduler = AndroidAlarmScheduler(context)

    /** Do pracy w tle, która ma trwać tak długo jak aplikacja, a nie jeden ekran. */
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val alarmRepository = AlarmRepository(database.alarmDao(), alarmScheduler)
    val wakeEventRepository = WakeEventRepository(database.wakeEventDao())
    val ringController = RingController(context)
    val settingsRepository = SettingsRepository.create(context)

    /** Czy zespół AI dostarczył już model (pliki w assets) i jaka to wersja. */
    val modelInfo = ModelInfo.read(context)

    /** Wersja aplikacji z build.gradle.kts (versionName), pokazywana w ustawieniach. */
    val appVersion: String =
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()

    // Prawdziwy model wczytujemy raz, przy pierwszym otwarciu kamery (to kilka MB, szkoda czytać je za każdym razem).
    private val realClassifier: ObjectClassifier? by lazy {
        TfliteObjectClassifier.createIfAvailable(context.applicationContext)
    }

    /**
     * Klasyfikator do rozpoznawania przedmiotu: prawdziwy model z assets, gdy tryb testowy jest wyłączony,
     * a w trybie testowym (albo gdy brakuje plików modelu) udawany klasyfikator.
     */
    fun createClassifier(objectToFind: RequiredObject, testMode: Boolean = false): ObjectClassifier {
        if (!testMode) {
            realClassifier?.let { return it }
        }
        return FakeObjectClassifier(pretendToSee = objectToFind.modelLabel ?: ModelLabels.FIRST)
    }
}
