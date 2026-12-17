# JunyoungJung · 2026-12-17
import json
import unittest
from threading import Thread
from urllib.parse import urlencode
from urllib.request import urlopen

from books import create_server


class BooksTest(unittest.TestCase):
    def setUp(self):
        self.server = create_server(0)
        self.addCleanup(self.server.server_close)
        Thread(target=self.server.serve_forever, daemon=True).start()
        self.addCleanup(self.server.shutdown)

    def search(self, query, number):
        params = urlencode({"q": query, "id": number})
        with urlopen(f"http://127.0.0.1:{self.server.server_port}/books?{params}", timeout=5) as response:
            self.assertEqual("close", response.getheader("Connection"))
            return json.load(response)

    def test_editions(self):
        self.assertEqual("코틀린 산책 · 초판", self.search("Kotlin", 1)["books"][0]["title"])
        self.assertEqual("코틀린 산책 · 개정판", self.search("Kotlin", 2)["books"][0]["title"])

    def test_unknown_book(self):
        self.assertEqual([], self.search("없는 책 & 1", 3)["books"])

    def test_http_error(self):
        from urllib.error import HTTPError
        with self.assertRaises(HTTPError) as error:
            self.search("error", 4)
        self.addCleanup(error.exception.close)
        self.assertEqual(503, error.exception.code)
        self.assertEqual("점검 중", json.load(error.exception)["message"])

    def test_connection_lost(self):
        from http.client import RemoteDisconnected
        with self.assertRaises(RemoteDisconnected):
            self.search("drop", 5)
