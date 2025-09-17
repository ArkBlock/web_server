from modules.util import eprint
import socket


class ApiSender:
    def __init__(self, local_print=False, local_socket=False):
        self.local_print = local_print
        if local_print:
            print(
                f"The {type(self).__name__} is initialized without UNIX Socket! (Local Print Mode)"
            )
            return

        self.sock = socket.socket(socket.AF_UNIX, socket.SOCK_STREAM)
        try:
            self.sock.connect(
                "arkblock.sock" if local_socket else "/var/run/arkblock.sock"
            )
        except Exception as err:
            eprint("Cannot connect to the ArkBlock UNIX socket:", err)
            raise err

    def close(self):
        try:
            self.sock.close()
        except Exception:
            pass

    def send_packet(self, packet: str):
        if self.local_print:
            print("Send packet ({}): {}".format(len(packet), packet))

        try:
            data = packet.encode("utf-8")
            # size
            self.sock.sendall(len(data).to_bytes(4, "big"))
            # data
            self.sock.sendall(data)
        except Exception as err:
            eprint(
                f"Cannot send the packet to ArkBlock UNIX socket! (Size: {len(packet)}):",
                err,
            )
