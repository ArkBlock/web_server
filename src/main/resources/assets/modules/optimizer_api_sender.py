import json
from typing import Any
from modules.api_sender import ApiSender


class OptimizerApiSender(ApiSender):
    def send_init(self):
        self.send_packet(json.dumps({"id": "INIT"}))

    def send_end(self, project: Any):
        self.send_packet(json.dumps({"id": "END", "project": project}))
