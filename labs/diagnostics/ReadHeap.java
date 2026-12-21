// 정준영 · 2026-12-21
// Android Studio에 포함된 Shark 2.14로 실습 앱의 정적 참조를 확인한다.
import java.io.File;
import java.util.Collections;
import shark.HprofHeapGraph;
import shark.HeapObject;
import shark.HeapValue;
import kotlin.sequences.SequencesKt;

class ReadHeap {
    public static void main(String[] paths) throws Exception {
        String type = "org.androidatlas.probe.DetailActivity";
        for (String path : paths) {
            File file = new File(path);
            try (var graph = HprofHeapGraph.Companion.openHeapGraph(file, null, Collections.emptySet())) {
                var screen = graph.findClassByName(type);
                var slots = screen.readStaticField("kept").getValueAsObjectArray();
                int retained = 0;
                int bytes = 0;
                for (HeapValue slot : SequencesKt.asIterable(slots.readElements())) {
                    if (slot.getAsObject() instanceof HeapObject.HeapInstance detail) {
                        retained++;
                        bytes += detail.readField(type, "preview").getValueAsPrimitiveArray().getByteSize();
                    }
                }
                System.out.printf("%s instances=%d kept=%d previewBytes=%d%n",
                    file.getName(), SequencesKt.count(screen.getInstances()), retained, bytes);
            }
        }
    }
}
