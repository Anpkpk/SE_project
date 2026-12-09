import os
import torch
import numpy as np
import tifffile
from torch.utils.data import Dataset
from torchvision.io import read_image

from src.configs.config import (
    NOISE_LEVEL,
    TRAIN_PAIRED_TRANSFORMS,
    VAL_PAIRED_TRANSFORMS,
    NOISY_PIXEL_TRANSFORM,
)

_COMMON_EXTS = {".jpg", ".jpeg", ".png", ".bmp", ".webp"}
_TIFF_EXTS   = {".tif", ".tiff"}
_SUPPORTED_EXTS = _COMMON_EXTS | _TIFF_EXTS

def _read_image_universal(path: str) -> torch.Tensor:
    ext = os.path.splitext(path)[1].lower()
    if ext in _TIFF_EXTS:
        arr = tifffile.imread(path)
        while arr.ndim > 3:
            arr = arr[0]
        if arr.ndim == 2:
            arr = arr[:, :, np.newaxis]
        arr = np.ascontiguousarray(arr.transpose(2, 0, 1))
        return torch.from_numpy(arr)
    else:
        return read_image(path)


class DenoiseDataset(Dataset):
    def __init__(
        self,
        clean_dir: str,
        noisy_dir: str = None,
        paired_transforms=TRAIN_PAIRED_TRANSFORMS,
        pixel_transform=NOISY_PIXEL_TRANSFORM,
        noise_level: float = NOISE_LEVEL,
        in_channels: int = 1 
    ):
        self.clean_dir         = clean_dir
        self.noisy_dir         = noisy_dir
        self.paired_transforms = paired_transforms
        self.pixel_transform   = pixel_transform
        self.noise_level       = noise_level
        self.in_channels       = in_channels

        self.img_names = sorted([
            f for f in os.listdir(clean_dir)
            if os.path.isfile(os.path.join(clean_dir, f))
            and os.path.splitext(f)[1].lower() in _SUPPORTED_EXTS
        ])

        if len(self.img_names) == 0:
            raise FileNotFoundError(f"no files found in '{clean_dir}'.")

    def __len__(self) -> int:
        return len(self.img_names)

    def _process_image(self, image: torch.Tensor) -> torch.Tensor:
        if self.in_channels == 1:
            if image.shape[0] == 3:
                image = image[0]*0.299 + image[1]*0.587 + image[2]*0.114
                image = image.unsqueeze(0)
            elif image.shape[0] > 3:
                image = image[0].unsqueeze(0)
        elif self.in_channels == 3:
            if image.shape[0] == 1:
                image = image.expand(3, -1, -1)
            elif image.shape[0] >= 4:
                image = image[:3]
        image = image.float()
        if image.dtype == torch.float32 and image.max() <= 1.0:
            pass
        elif image.max() > 255:
            image = image / 65535.0  # uint16 TIFF
        else:
            image = image / 255.0    # uint8

        return image

    def __getitem__(self, idx: int):
        img_name = self.img_names[idx]

        clean_path  = os.path.join(self.clean_dir, img_name)
        clean_image = _read_image_universal(clean_path)
        clean_image = self._process_image(clean_image)

        if self.noisy_dir is not None:
            # Real noise
            noisy_path  = os.path.join(self.noisy_dir, img_name)
            noisy_image = _read_image_universal(noisy_path)
            noisy_image = self._process_image(noisy_image)
        else:
            noise       = torch.randn_like(clean_image) * self.noise_level
            noisy_image = clean_image + clean_image * noise
            noisy_image = torch.clamp(noisy_image, 0.0, 1.0)

        if self.paired_transforms is not None:
            noisy_image, clean_image = self.paired_transforms(noisy_image, clean_image)

        if self.pixel_transform is not None:
            noisy_image = self.pixel_transform(noisy_image)

        return noisy_image, clean_image