import json
import socket
import sys

def eprint(*args, **kwargs):
    print(*args, file=sys.stderr, **kwargs)

class ApiSender():
    def __init__(self, local_test=False):
        self.sock = socket.socket(socket.AF_UNIX, socket.SOCK_STREAM)
        try:
            self.sock.connect("bit41.sock" if local_test else "/var/run/bit41.sock")
        except Exception as err:
            eprint("Cannot connect to the bit41 UNIX socket:", err)

    def close(self):
        try:
            self.sock.close()
        except Exception:
            pass

    def send_packet(self, packet: str):
        try:
            # size
            self.sock.sendall(len(packet).to_bytes(4))
            # data
            self.sock.sendall(packet.encode())
        except Exception as err:
            eprint(f"Cannot send the packet to bit41 UNIX socket! (Size: {len(packet)}):", err)

    def send_progress(
        self,
        epochs: int,
        total_epochs: int,
        batches: list[int],
        total_batches: int,
        epoch_total_durations: list[int],
        batch_per_durations: list[int],
        loss: list[float],
        acc: list[float],
        val_loss: list[float],
        val_acc: list[float]
    ):
        self.send_packet(json.dumps({
            "id": "Progress",

            "epochs": epochs,
            "total_epochs": total_epochs,
            "batches": batches,
            "total_batches": total_batches,
            "epoch_total_durations": epoch_total_durations,
            "batch_per_durations": batch_per_durations,
            "loss": loss,
            "acc": acc,
            "val_loss": val_loss,
            "val_acc": val_acc
        }))

    def send_end(self, loss: list[float], acc: list[float], val_loss: list[float], val_acc: list[float]):
        self.send_packet(json.dumps({
            "id": "End",

            "loss": loss,
            "acc": acc,
            "val_loss": val_loss,
            "val_acc": val_acc
        }))
