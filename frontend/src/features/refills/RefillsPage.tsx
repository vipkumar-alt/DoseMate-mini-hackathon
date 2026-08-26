import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import {
  Box,
  Typography,
  Grid,
  Card,
  CardContent,
  CardActions,
  Button,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Chip,
  Alert,
  CircularProgress,
  Stack,
} from '@mui/material'
import WarningAmberIcon from '@mui/icons-material/WarningAmber'
import EditIcon from '@mui/icons-material/Edit'

import { refillsApi, type RefillStatus } from '@/api/refills'

export default function RefillsPage() {
  const queryClient = useQueryClient()
  const [selectedMed, setSelectedMed] = useState<RefillStatus | null>(null)
  const [quantity, setQuantity] = useState('')
  const [threshold, setThreshold] = useState('')

  const { data: refills, isLoading } = useQuery({
    queryKey: ['refills'],
    queryFn: refillsApi.list,
  })

  const updateMutation = useMutation({
    mutationFn: ({ medId, qty, thresh }: { medId: string; qty: number; thresh?: number }) =>
      refillsApi.update(medId, qty, thresh),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['refills'] })
      queryClient.invalidateQueries({ queryKey: ['lowSupply'] })
      setSelectedMed(null)
    },
  })

  const handleOpenEdit = (refill: RefillStatus) => {
    setSelectedMed(refill)
    setQuantity(refill.quantityRemaining?.toString() || '0')
    setThreshold(refill.refillThreshold?.toString() || '0')
  }

  const handleSave = () => {
    if (!selectedMed) return
    updateMutation.mutate({
      medId: selectedMed.medicationId,
      qty: parseFloat(quantity) || 0,
      thresh: parseFloat(threshold) || 0,
    })
  }

  return (
    <Box sx={{ py: 3 }}>
      <Typography variant="h4" fontWeight={700} sx={{ mb: 1 }}>
        Refill & Supply Tracker
      </Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 4 }}>
        Monitor your remaining medication quantities and receive low-supply alerts before you run out.
      </Typography>

      {isLoading ? (
        <Box sx={{ display: 'flex', justifyContent: 'center', py: 6 }}>
          <CircularProgress />
        </Box>
      ) : !refills || refills.length === 0 ? (
        <Alert severity="info">No active medications configured for refill tracking.</Alert>
      ) : (
        <Grid container spacing={2.5}>
          {refills.map((item) => (
            <Grid item xs={12} sm={6} md={4} key={item.medicationId}>
              <Card
                variant="outlined"
                sx={{
                  borderRadius: 3,
                  borderColor: item.isLowSupply ? 'error.main' : 'divider',
                  bgcolor: item.isLowSupply ? 'error.50' : 'background.paper',
                }}
              >
                <CardContent>
                  <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 1 }}>
                    <Typography variant="h6" fontWeight={700}>
                      {item.medicationName}
                    </Typography>
                    {item.isLowSupply ? (
                      <Chip
                        icon={<WarningAmberIcon />}
                        label="Low Supply"
                        color="error"
                        size="small"
                      />
                    ) : (
                      <Chip label="Sufficient" color="success" size="small" variant="outlined" />
                    )}
                  </Box>

                  <Stack spacing={1} sx={{ mt: 2 }}>
                    <Typography variant="body2" color="text.secondary">
                      Remaining: <strong>{item.quantityRemaining ?? 0} units</strong>
                    </Typography>
                    <Typography variant="body2" color="text.secondary">
                      Alert Threshold: <strong>{item.refillThreshold ?? 0} units</strong>
                    </Typography>
                    {item.estimatedDosesRemaining != null && (
                      <Typography variant="body2" color="text.secondary">
                        Estimated Doses: <strong>~{item.estimatedDosesRemaining}</strong>
                      </Typography>
                    )}
                  </Stack>
                </CardContent>

                <CardActions sx={{ justifyContent: 'flex-end', px: 2, pb: 2 }}>
                  <Button
                    size="small"
                    startIcon={<EditIcon />}
                    onClick={() => handleOpenEdit(item)}
                  >
                    Update Quantity
                  </Button>
                </CardActions>
              </Card>
            </Grid>
          ))}
        </Grid>
      )}

      {/* Edit Refill Dialog */}
      <Dialog open={!!selectedMed} onClose={() => setSelectedMed(null)} maxWidth="xs" fullWidth>
        <DialogTitle>Update Supply — {selectedMed?.medicationName}</DialogTitle>
        <DialogContent>
          <Stack spacing={2} sx={{ mt: 1 }}>
            <TextField
              label="Remaining Quantity (units)"
              type="number"
              value={quantity}
              onChange={(e) => setQuantity(e.target.value)}
              fullWidth
              required
            />
            <TextField
              label="Low Supply Alert Threshold (units)"
              type="number"
              value={threshold}
              onChange={(e) => setThreshold(e.target.value)}
              fullWidth
            />
          </Stack>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setSelectedMed(null)}>Cancel</Button>
          <Button variant="contained" onClick={handleSave} disabled={updateMutation.isPending}>
            Save Changes
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  )
}
