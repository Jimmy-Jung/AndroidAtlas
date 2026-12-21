"""정준영 · 2026-12-18 · 실습별 읽기 자료와 배포용 소스를 대조한다."""
from io import BytesIO
from html import unescape
import json
from pathlib import Path
import re
from textwrap import indent
import tomllib
import unittest
from zipfile import ZipFile

from android_atlas.publisher import build_site

ROOT = Path(__file__).resolve().parents[1]


class ReaderTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.site = build_site(ROOT)
        cls.book = json.loads(cls.site["book-data.js"].decode().removeprefix("export const book = "))
        cls.plans = {}
        for release in sorted((ROOT / "production").glob("p[0-9][0-9]-release.json")):
            project = release.stem.removesuffix("-release")
            cls.plans[project] = tomllib.loads(release.with_name(f"{project}.toml").read_text())

    def test_clip_locations_follow_the_scene_instead_of_image_order(self):
        data = self.site["reader-extension.js"].decode().splitlines()[0]
        lessons = json.loads(data.removeprefix("const lessons = "))
        create, avd = lessons["p00-2"]["clips"]
        self.assertEqual(create["poster"], "assets/template.jpg")
        self.assertEqual(avd["poster"], "assets/target.jpg")
        # MP4 표시 폭에는 소수 픽셀이 있지만 브라우저의 videoWidth는 정수다.
        width, height = map(float, create["ratio"].split("/"))
        self.assertAlmostEqual(width / height, 1600 / 1000, delta=0.001)
        self.assertEqual([clip["poster"] for clip in lessons["p09-4"]["clips"]], [
            "assets/p09-before.jpg", "assets/p09-view-both.jpg",
            "assets/p09-compose-both.jpg", "assets/p09-uikit-both.jpg",
        ])
        debug = lessons["p07-5"]["clips"][1]
        self.assertNotIn("poster", debug)
        self.assertIn(debug["heading"], next(s["html"] for s in self.book["sections"] if s["id"] == "p07-5"))

    def test_preface_and_learning_path_keep_the_first_exercise_at_1_1(self):
        intro, guide = self.book["frontMatter"]
        self.assertEqual(intro["id"], "intro")
        self.assertEqual(intro["title"], "들어가며")
        self.assertIn('href="#book/path"', intro["html"])
        self.assertIn('href="#book/p00-1"', intro["html"])
        self.assertEqual(guide["id"], "path")
        self.assertTrue({"intro", "path"}.isdisjoint(s["id"] for s in self.book["sections"]))
        first = self.book["sections"][0]
        self.assertEqual((first["id"], first["label"]), ("p00-1", "1.1"))

    def test_learning_path_links_to_first_step_of_each_release(self):
        guide = self.book["frontMatter"][1]
        self.assertEqual(guide["title"], "이 책의 구성과 학습 경로")
        links = re.findall(r'href="#book/([^"]+)"', guide["html"])
        self.assertIn("intro", links)
        self.assertLessEqual(set(links), {"intro", *(section["id"] for section in self.book["sections"])})
        for project in self.plans:
            self.assertIn(f"{project}-1", links)

    def test_section_ids_match_full_plan_and_return_to_practice(self):
        volumes = (ROOT / "docs/volumes.md").read_text()
        topics = re.findall(r'<a id="(v\d+-\d+)"></a>', volumes)
        self.assertCountEqual(topics, [f"v{volume:02}-{chapter}" for volume in range(1, 21)
                                      for chapter in range(1, 6)])
        steps = [step["id"] for plan in self.plans.values() for step in plan["steps"]]
        self.assertEqual((len(self.plans), len(steps)), (14, 63))
        sections = self.book["sections"]
        self.assertCountEqual([s["id"] for s in sections], steps + topics)
        index = {s["id"]: s for s in sections}
        for topic in topics:
            apps = set(index[topic]["applications"]).intersection(steps)
            self.assertTrue(apps, topic)
            for key in apps:
                with self.subTest(topic=topic, step=key):
                    self.assertIn(topic, index[key]["prerequisites"] + index[key]["related"])
                    self.assertIn(f'href="#book/{key}"', index[topic]["html"])

    def test_planned_topics_link_back_to_each_released_step(self):
        sections = {section["id"]: section for section in self.book["sections"]}
        for plan in self.plans.values():
            for step in plan["steps"]:
                key = step["id"]
                self.assertEqual(sections[key]["prerequisites"], step["topics"])
                for topic in step["topics"]:
                    with self.subTest(step=key, topic=topic):
                        self.assertIn(f'href="#book/{topic}"', sections[key]["html"])
                        self.assertIn(key, sections[topic]["applications"])
                        self.assertIn(f'href="#book/{key}"', sections[topic]["html"])

    def test_downloads_match_projects(self):
        # 기존 독자가 내려받던 폴더명과 P00의 짧은 다운로드 주소를 보존한다.
        original = {"p00": "HelloAndroid", "p01": "ProfileCard", "p02": "KeyCalc",
                    "p03": "LengthLab", "p04": "TaskPair"}
        for project, folder in original.items():
            self.assertEqual(self.plans[project]["folder"], folder)

        data = self.site["reader-extension.js"].decode().splitlines()[0]
        lessons = json.loads(data.removeprefix("const lessons = "))
        for project, plan in self.plans.items():
            folder = plan["folder"]
            url = "downloads" if project == "p00" else f"downloads/{project}"
            for step in plan["steps"]:
                lesson = lessons[step["id"]]
                self.assertEqual(lesson["download"], url + "/")
                self.assertEqual(lesson["folder"], folder)
            for variant in ("starter", "solution"):
                src = ROOT / "book/practice" / project / variant
                with self.subTest(project=project, variant=variant):
                    with ZipFile(BytesIO(self.site[f"{url}/{variant}.zip"])) as archive:
                        self.assertTrue(archive.getinfo(folder + "/gradlew").external_attr >> 16 & 0o111)
                        self.assertCountEqual(archive.namelist(), {
                            folder + "/" + str(path.relative_to(src))
                            for path in src.rglob("*") if path.is_file() and path.name != ".DS_Store"
                        })
                        for member in archive.namelist():
                            self.assertTrue(member.startswith(folder + "/"))
                            path = src / member.removeprefix(folder + "/")
                            self.assertEqual(archive.read(member), path.read_bytes())
                        for path in (src / "app/src").rglob("*"):
                            if path.is_file() and path.name != ".DS_Store":
                                self.assertIn(folder + "/" + str(path.relative_to(src)), archive.namelist())

    def test_profile_steps_reconstruct_solution(self):
        directory = ROOT / "book/content/01-실습/02-프로필 카드"
        project = ROOT / "book/practice/p01"
        file = "app/src/main/java/org/androidatlas/profile/ProfileCard.kt"
        original = (project / "starter" / file).read_text()
        solution = (project / "solution" / file).read_text()
        blocks = [block for chapter in sorted(directory.glob("*.md"))
                  for block in re.findall(r"```kotlin\n(.*?)\n```", chapter.read_text(), re.S)]
        identity, details, scroll = blocks
        card = original[:original.index("fun Identity(")] + identity + "\n\n@Composable\n" + details
        card = card.replace("            modifier = Modifier.padding(22.dp),", indent(scroll, " " * 12))
        card = card.replace("                text = profile.name,",
                            "                text = profile.name,\n                modifier = Modifier.semantics { heading() },")
        card = card.replace("            Details(profile)", "            Details(profile)\n            CheerButton(profile.name)")
        # 마지막 함수는 교재가 완성 소스에서 직접 가져온다.
        card += "\n\n@Composable\n" + solution[solution.index("fun CheerButton("):]
        self.assertEqual(card, solution)

    def test_calculator_steps_reconstruct_solution(self):
        blocks = {section["id"]: [unescape(code) for code in re.findall(
            r'<pre><code[^>]*>(.*?)</code></pre>', section["html"], re.S)]
            for section in self.book["sections"] if section["id"].startswith("p02-")}
        _, input_code = blocks["p02-1"]
        calculate, equals, tests, _ = blocks["p02-2"]
        source = input_code.replace("    if (key in listOf",
                                    indent(equals, "    ") + "    if (key in listOf")
        app = ROOT / "book/practice/p02"
        folder = Path("app/src/main/java/org/androidatlas/calculator")
        solution = app / "solution" / folder
        self.assertEqual(source + "\n" + calculate, (solution / "Calculator.kt").read_text())
        main = (app / "starter" / folder / "MainActivity.kt").read_text()
        main = main.replace("display = key", "display = press(display, key)")
        main = main.replace("by remember {", "by rememberSaveable {")
        self.assertEqual(main, (solution / "MainActivity.kt").read_text())
        self.assertTrue(main.endswith(blocks["p02-3"][-1]))
        self.assertEqual(tests, next((app / "solution/app/src/test").rglob("CalculatorTest.kt")).read_text())

    def test_length_steps_reconstruct_solution(self):
        blocks = {section["id"]: [unescape(code) for code in re.findall(
            r'<pre><code[^>]*>(.*?)</code></pre>', section["html"], re.S)]
            for section in self.book["sections"] if section["id"].startswith("p03-")}
        project = ROOT / "book/practice/p03"
        starter = project / "starter"
        original, parser, answer = blocks["p03-1"]
        units, choice, selectors = blocks["p03-2"]
        convert, read, converter = blocks["p03-3"]
        before, tests, _, after = blocks["p03-4"]
        folder = Path("app/src/main/java/org/androidatlas/length")
        main = (starter / folder / "MainActivity.kt").read_text()
        controls = (starter / folder / "Controls.kt").read_text()
        self.assertIn(units, controls)
        self.assertIn(choice.strip(), controls)
        self.assertTrue(main.endswith(original))
        self.assertIn(answer.strip().replace("숫자로 읽은 값", "변환 전 · 입력값"), selectors)
        updated = selectors.replace('Answer("변환 전 · 입력값", readLength(raw))',
                                    'Answer("변환 결과", readLength(raw, from, to))')
        self.assertEqual(updated, converter)
        self.assertEqual(before.replace("HALF_EVEN", "HALF_UP"), indent(after, "    "))
        source = parser[:parser.index("fun readLength")] + read + "\n" + convert
        source = source.replace("private val decimal", "import java.math.BigDecimal\nimport java.math.RoundingMode\n\nprivate val decimal")
        source = source.replace("    val shown = result.stripTrailingZeros().toPlainString()\n", indent(after, "    "))
        files = {folder / "MainActivity.kt": main.removesuffix(original) + converter,
                 folder / "Conversion.kt": source,
                 Path("app/src/test/java/org/androidatlas/length/ConversionTest.kt"): tests}
        for path, content in files.items():
            with self.subTest(file=path):
                self.assertEqual(content, (project / "solution" / path).read_text())

    def test_task_steps_reconstruct_solution(self):
        blocks = {section["id"]: [unescape(code) for code in re.findall(
            r'<pre><code[^>]*>(.*?)</code></pre>', section["html"], re.S)]
            for section in self.book["sections"] if section["id"].startswith("p04-")}
        project = ROOT / "book/practice/p04"
        starter, solution = project / "starter", project / "solution"
        task, _ = blocks["p04-1"]
        memory, main = blocks["p04-3"]
        dao, query, writes = blocks["p04-4"]
        xml, bind, swift = blocks["p04-5"]
        folder = Path("app/src/main/java/org/androidatlas/tasks")
        manifest = Path("app/src/main/AndroidManifest.xml")
        model = memory.replace("    private val rows = MutableStateFlow(emptyList<Task>())\n", indent(query, "    "))
        model = model[:model.index("    fun add()")] + writes
        manifestText = (starter / manifest).read_text().replace("    </application>", indent(xml, "        ")+"    </application>")
        files = {folder / "MainActivity.kt": main, folder / "TaskModel.kt": model,
                 folder / "TaskDao.kt": dao, manifest: manifestText}
        self.assertEqual(task, (starter / folder / "Task.kt").read_text())
        self.assertIn(bind, (solution / folder / "XmlActivity.kt").read_text())
        self.assertIn(swift, (solution / "iOS/SwiftUI/TaskPairApp.swift").read_text())
        for path, content in files.items():
            with self.subTest(file=path):
                self.assertEqual(content, (solution / path).read_text())

    def test_check_example_matches_task_model(self):
        section = next(s for s in self.book["sections"] if s["id"] == "v09-2")
        excerpt = re.search(r"<pre><code[^>]*>(.*?)</code></pre>", section["html"], re.S)
        source = ROOT / "book/practice/p04/solution/app/src/main/java/org/androidatlas/tasks/TaskModel.kt"
        code = unescape(excerpt[1])
        self.assertIn("dao.toggle(task.id)", code)
        self.assertIn(indent(code, "    "), source.read_text())

    def test_every_movie_has_korean_cues(self):
        movies = {path[:-4] for path in self.site if path.endswith(".mp4")}
        captions = {path[:-4] for path in self.site if path.endswith(".vtt")}
        self.assertEqual(movies, captions)
        for name in movies:
            content = self.site[name + ".vtt"].decode()
            self.assertIn(" --> ", content)
            self.assertRegex(content, "[가-힣]")
