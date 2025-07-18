import json
import socket
import sys


def eprint(*args, **kwargs):
    print(*args, file=sys.stderr, **kwargs)


class ApiSender:
    def __init__(self, local_print=False, local_socket=False):
        self.local_print = local_print
        if local_print:
            print(
                "The ApiSender is initialized without UNIX Socket! (Local Print Mode)"
            )
            return

        self.sock = socket.socket(socket.AF_UNIX, socket.SOCK_STREAM)
        try:
            self.sock.connect(
                "arkblock.sock" if local_socket else "/var/run/arkblock.sock"
            )
        except Exception as err:
            eprint("Cannot connect to the ArkBlock UNIX socket:", err)

    def close(self):
        try:
            self.sock.close()
        except Exception:
            pass

    def send_packet(self, packet: str):
        if self.local_print:
            print("Send packet ({}): {}".format(len(packet), packet))

        try:
            # size
            self.sock.sendall(len(packet).to_bytes(4))
            # data
            self.sock.sendall(packet.encode())
        except Exception as err:
            eprint(
                f"Cannot send the packet to ArkBlock UNIX socket! (Size: {len(packet)}):",
                err,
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
