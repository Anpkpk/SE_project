class L1_SSIM_Loss(nn.Module):
    def __init__(self, alpha=0.84, channel=1, data_range=1.0):
        super().__init__()
        self.alpha = alpha
        self.l1_loss = nn.L1Loss()
        
        self.ssim_module = SSIM(data_range=data_range, size_average=True, channel=channel)

    def forward(self, pred, target):
        l1 = self.l1_loss(pred, target)
        
        ssim_val = self.ssim_module(pred, target)
        ssim_loss = 1.0 - ssim_val

        total_loss = (self.alpha * ssim_loss) + ((1.0 - self.alpha) * l1)
        
        return total_loss
