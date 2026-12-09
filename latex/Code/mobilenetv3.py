import os
import numpy as np
import cv2
import torch
import torch.nn as nn
import torch.nn.functional as F
import torchvision.transforms as transforms
import torchvision.models as models

class FaceNet(nn.Module):

    def __init__(self, embedding_dim=256):
        super().__init__()

        base = models.mobilenet_v3_large(
            weights=models.MobileNet_V3_Large_Weights.DEFAULT
        )

        self.features = base.features
        self.pool = nn.AdaptiveAvgPool2d(1)

        in_feat = base.classifier[0].in_features
        self.fc = nn.Linear(in_feat, embedding_dim)

    def forward(self, x):
        x = self.features(x)
        x = self.pool(x)
        x = torch.flatten(x, 1)
        x = self.fc(x)

        x = F.normalize(x, dim=1)
        return x