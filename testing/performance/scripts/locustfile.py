"""Locust virtual-user load test script for SafeCarWeb & SafeCar PHP API."""

from locust import HttpUser, between, task


class SafeCarVirtualUser(HttpUser):
    wait_time = between(1, 3)

    @task(3)
    def load_web_home(self):
        self.client.get("/", name="SafeCarWeb /")

    @task(1)
    def check_history_api(self):
        # Only active when targeting PHP backend host
        if "SafeCar" in (self.host or ""):
            self.client.get("/get_history.php?email=user@safecar.ai", name="get_history.php")
