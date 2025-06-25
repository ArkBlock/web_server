from keras import callbacks
from api_sender import ApiSender

import time
import numpy as np

# 현재 배치
# 현재 에폭
# 배치 시간 리스트 -> 에폭당 평균 배치 시간 리스트
# 에폭 걸린 시간 리스트
# 현재 에포크
# 총 에포크

class ProgressCallback(callbacks.Callback):
    def __init__(self, X, y, sender):
        self.X = X
        self.y = y
        self.sender = sender

################################################################################

    def on_train_begin(self, logs=None):
        self.batch_times = np.empty((self.params['steps']))
        self.batch_mean_time = np.empty((self.params['epochs']))
        self.epoch_times = np.empty((self.params['epochs']))
        self.val_loss = np.empty((self.params['epochs']))
        self.val_acc = np.empty((self.params['epochs']))
        self.total_epochs = self.params['epochs']                           #====================== 총 에포크
        self.total_batchs = self.params['epochs'] * self.params['steps']    #====================== 총 배치

################################################################################

    def on_batch_begin(self, batch, logs=None): 
        self.end_time = time.time()
        self.start_time = time.time()
        self.current_batch = batch      #====================== 현재 배치

################################################################################

    def on_batch_end(self, batch, logs=None):
        self.batch_duration = int((self.end_time-self.start_time)*1000)
        self.batch_times[batch-1] = self.batch_duration
        self.batch_times_mean = np.mean(self.batch_times[:batch])
        self.batch_times_mean = np.int32(self.batch_times_mean)
        loss, acc = self.model.evaluate(self.X,self.y,verbose=0)            #===================== 에폭 당 손실 정확
        print(f"loss: {loss}\nacc: {acc}")
        print(f"{batch} / {self.params['steps']} : {self.batch_times_mean} ms")

################################################################################

    def on_epoch_begin(self, epoch, logs=None): 
        self.epoch_start = time.time()
        self.current_epoch = epoch      #===================== 현재 에폭

################################################################################

    def on_epoch_end(self, epoch, logs=None):
        self.epoch_end = time.time()
        self.epoch_duration = int((self.epoch_end-self.epoch_start)*1000)
        self.epoch_times[epoch-1] = self.epoch_duration #===================================== 에폭 시간 리스트
        self.batch_mean_time[epoch-1] = self.batch_times_mean
        print(f"============= {epoch} ============= {self.epoch_duration} {self.batch_times_mean}ms") #========= 에폭크 당 배치 시간 평균 리스트
        val_loss = logs.get('val_loss')
        print(val_loss)
        val_acc = logs.get('val_accuracy')
        print(val_acc)
        self.val_loss[epoch-1] = val_loss       #================================= 에폭 당 손실 리스트
        self.val_acc[epoch-1] = val_acc         #================================= 에폭 당 정확 리스트
        if (val_acc is not None) and (val_loss is not None):
            print(f"val_loss: {val_loss}\nval_acc: {val_acc}")
