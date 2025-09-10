import json
from modules.api_sender import ApiSender


class TrainApiSender(ApiSender):
    def send_init(self, summary: str, detailed_summary: str):
        self.send_packet(
            json.dumps(
                {
                    "id": "INIT",
                    "summary": summary,
                    "detailed_summary": detailed_summary,
                }
            )
        )

    def send_progress_init(self, total_batches: int, total_epochs: int):
        self.send_packet(
            json.dumps(
                {
                    "id": "PROGRESS_INIT",
                    "total_batches": total_batches,
                    "total_epochs": total_epochs,
                }
            )
        )

    def send_progress_batch(
        self,
        batch: int,
        total_batches: int,
        epoch_total_duration: int,
        batch_per_duration: int,
        loss: float,
        acc: float,
    ):
        self.send_packet(
            json.dumps(
                {
                    "id": "PROGRESS_BATCH",
                    "batch": batch,
                    "total_batches": total_batches,
                    "epoch_total_duration": epoch_total_duration,
                    "batch_per_duration": batch_per_duration,
                    "loss": loss,
                    "acc": acc,
                }
            )
        )

    def send_progress_epoch(
        self,
        epoch: int,
        total_epochs: int,
        val_loss: float | None,
        val_acc: float | None,
    ):
        self.send_packet(
            json.dumps(
                {
                    "id": "PROGRESS_EPOCH",
                    "epoch": epoch,
                    "total_epochs": total_epochs,
                    "val_loss": val_loss,
                    "val_acc": val_acc,
                }
            )
        )

    def send_end(
        self,
        loss: list[float],
        acc: list[float],
        val_loss: list[float],
        val_acc: list[float],
    ):
        self.send_packet(
            json.dumps(
                {
                    "id": "END",
                    "loss": loss,
                    "acc": acc,
                    "val_loss": val_loss,
                    "val_acc": val_acc,
                }
            )
        )

    def send_test_init(self):
            self.send_packet(
                json.dumps(
                    {
                        "id": "TEST_INIT"
                    }
                )
            )

    def send_test_progress(
            self,
            images: list[str]
        ):
            self.send_packet(
                json.dumps(
                    {
                        "id": "TEST_PROGRESS",
                        "images": images
                    }
                )
            )

    def send_test_end(
            self,
            result: list[float]
        ):
            self.send_packet(
                json.dumps(
                    {
                        "id": "TEST_END",
                        "result": result
                    }
                )
            )
