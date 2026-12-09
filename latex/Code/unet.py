class DoubleConv(nn.Module):
    """Block (Conv2d => InstanceNorm => ReLU) * 2"""
    def __init__(self, in_channels, out_channels):
        super(DoubleConv, self).__init__()
        self.double_conv = nn.Sequential(
            nn.Conv2d(in_channels, out_channels, kernel_size=3, padding=1, bias=False),
            
            nn.InstanceNorm2d(out_channels, affine=True),
            nn.ReLU(inplace=True),
            nn.Conv2d(out_channels, out_channels, kernel_size=3, padding=1, bias=False),
            nn.InstanceNorm2d(out_channels, affine=True),
            nn.ReLU(inplace=True)
        )

    def forward(self, x):
        return self.double_conv(x)

class UNet(nn.Module):
    def __init__(self, in_channels=3, out_channels=1, features=[64, 128, 256, 512]):
        """
        Initialize U-Net
        :param in_channels: input channels
        :param out_channels: output classes
        :param features: number of features for each layer in the encoder/decoder. [64, 128, 256, 512]
        """
        super(UNet, self).__init__()
        self.downs = nn.ModuleList()
        self.ups = nn.ModuleList()
        self.pool = nn.MaxPool2d(kernel_size=2, stride=2)

        # 1. ENCODER (Downsampling)
        for feature in features:
            self.downs.append(DoubleConv(in_channels, feature))
            in_channels = feature

        # 2. BOTTLENECK
        self.bottleneck = DoubleConv(features[-1], features[-1] * 2)

        # 3. DECODER (Upsampling)
        for feature in reversed(features):
            self.ups.append(
                nn.Sequential(
                    nn.Upsample(scale_factor=2, mode='bilinear', align_corners=True),
                    nn.Conv2d(feature * 2, feature, kernel_size=3, padding=1, bias=False),
                    nn.InstanceNorm2d(feature, affine=True),
                    nn.ReLU(inplace=True)
                )
            )
            # Block DoubleConv 
            self.ups.append(DoubleConv(feature * 2, feature))

        # 4. FINAL CONVOLUTION 
        self.final_conv = nn.Conv2d(features[0], out_channels, kernel_size=1)

    def forward(self, x):
        skip_connections = []
        input_x = x
        # Encoder
        for down in self.downs:
            x = down(x)
            skip_connections.append(x) 
            x = self.pool(x)

        # Bottleneck
        x = self.bottleneck(x)

        skip_connections = skip_connections[::-1]

        for i in range(0, len(self.ups), 2):
            x = self.ups[i](x) # Up-convolution (Resize-Conv)
            skip_connection = skip_connections[i//2]

            if x.shape != skip_connection.shape:
                x = F.interpolate(x, size=skip_connection.shape[2:], mode="bilinear", align_corners=True)

            concat_skip = torch.cat((skip_connection, x), dim=1)
            
            x = self.ups[i+1](concat_skip)

        noise_map = self.final_conv(x)

        clean_image = input_x - noise_map
        
        return torch.sigmoid(clean_image)