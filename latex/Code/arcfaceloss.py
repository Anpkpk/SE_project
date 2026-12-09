class ArcFaceLoss(nn.Module):

    def __init__(self, embedding_dim, num_classes, s=30.0, m=0.5):
        super().__init__()

        self.s = s
        self.m = m

        self.weight = nn.Parameter(
            torch.FloatTensor(num_classes, embedding_dim)
        )

        nn.init.xavier_uniform_(self.weight)

    def forward(self, embeddings, labels):
        embeddings = F.normalize(embeddings)
        weight = F.normalize(self.weight)

        cosine = F.linear(embeddings, weight)

        theta = torch.acos(torch.clamp(cosine, -1+1e-7, 1-1e-7))
        target_logits = torch.cos(theta + self.m)

        one_hot = F.one_hot(labels, num_classes=cosine.size(1)).float()

        logits = cosine * (1 - one_hot) + target_logits * one_hot
        logits *= self.s

        loss = F.cross_entropy(logits, labels)
        return loss