from keras import callbacks
import time
import numpy as np
from scipy import stats

class ProgressCallback(callbacks.Callback):
    def __init__(self, X, y, sender):
        self.X = X
        self.y = y
        self.sender = sender

    def on_train_begin(self, logs=None):
        self.total_epochs = self.params['epochs']
        self.total_batches = self.params['steps']

        self.sender.send_progress_init(
            self.total_batches,
            self.total_epochs
        )

    def on_batch_begin(self, batch, logs=None):
        self.batch_start = time.time()
        self.current_batch = batch

    def on_batch_end(self, batch, logs=None):
        self.epoch_duration = int((time.time() - self.epoch_start) * 1000)
        self.batch_duration = int((time.time() - self.batch_start) * 1000)
        self.batch_durations[batch] = self.batch_duration

        # TODO: 에폭 당 손실, 정확
        #val_loss, val_acc = self.model.evaluate(self.X, self.y, verbose=0)

        self.sender.send_progress_batch(
            batch + 1,
            self.total_batches,
            self.epoch_duration,
            stats.tmean(self.batch_durations, (0, None)),
            logs.get('loss'),
            logs.get('accuracy')
        )

    def on_epoch_begin(self, epoch, logs=None):
        self.epoch_start = time.time()
        self.batch_durations = np.zeros((self.total_batches), dtype=np.int32)
        self.batch_durations[:] = -1
        self.batch_mean_time = 0

        self.sender.send_progress_epoch(
            epoch + 1,
            self.total_epochs,
            None,
            None
        )

    def on_epoch_end(self, epoch, logs=None):
        self.epoch_end = time.time()
        val_loss = logs.get('val_loss')
        val_acc = logs.get('val_accuracy')

        self.sender.send_progress_epoch(
            epoch + 1,
            self.total_epochs,
            val_loss,
            val_acc
        )
