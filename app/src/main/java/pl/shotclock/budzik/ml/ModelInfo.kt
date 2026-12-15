package pl.shotclock.budzik.ml

import android.content.Context

/** Pliki modelu od zespołu AI w folderze app/src/main/assets. */
object ModelFiles {
    const val MODEL = "model.tflite"
    const val LABELS = "labels.txt"
    const val THRESHOLD = "threshold.txt"

    /**
     * Wersja modelu pokazywana na ekranach „Przedmioty” i „Ustawienia”.
     * Zespół AI zmienia ją przy każdym nowym pliku model.tflite, żeby na demo było widać, który model działa.
     */
    const val VERSION = "EfficientNetV2-B0 1.0"
}

/** Czy prawdziwy model jest w aplikacji i jaka to wersja. */
data class ModelInfo(
    val isAvailable: Boolean,
    val version: String,
) {
    companion object {
        /** Sprawdza, czy w assets jest komplet trzech plików modelu. Nie wczytuje samego modelu, więc jest szybkie. */
        fun read(context: Context): ModelInfo {
            val files = context.assets.list("").orEmpty()
            return ModelInfo(
                isAvailable = ModelFiles.MODEL in files && ModelFiles.LABELS in files && ModelFiles.THRESHOLD in files,
                version = ModelFiles.VERSION,
            )
        }
    }
}

/** Którego klasyfikatora używa aplikacja. */
enum class ClassifierMode {
    /** Udawany model, bo tak wybrano w ustawieniach. */
    Test,

    /** Udawany model, bo zespół AI nie dostarczył jeszcze pliku model.tflite. */
    NoModel,

    /** Prawdziwy model z assets. */
    Real,
}

/** Czysta funkcja: prawdziwy model działa tylko wtedy, gdy jest w aplikacji i tryb testowy jest wyłączony. */
fun classifierMode(testMode: Boolean, modelAvailable: Boolean): ClassifierMode = when {
    testMode -> ClassifierMode.Test
    !modelAvailable -> ClassifierMode.NoModel
    else -> ClassifierMode.Real
}
