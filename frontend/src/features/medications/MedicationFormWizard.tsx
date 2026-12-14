import React, { useState, useEffect } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import {
  Box,
  Typography,
  Paper,
  Stack,
  TextField,
  MenuItem,
  Button,
  Grid,
  Chip,
  IconButton,
  Alert,
  CircularProgress,
} from '@mui/material'
import AddCircleOutlineIcon from '@mui/icons-material/AddCircleOutline'
import RemoveCircleOutlineIcon from '@mui/icons-material/RemoveCircleOutline'
import ArrowBackIcon from '@mui/icons-material/ArrowBack'
import PhotoCameraOutlinedIcon from '@mui/icons-material/PhotoCameraOutlined'
import { createWorker } from 'tesseract.js'

import { medicationsApi } from '@/api/medications'
import { schedulesApi } from '@/api/schedules'
import { prescriptionsApi } from '@/api/prescriptions'
import { useAuth } from '@/hooks/useAuth'
import type { MedicationForm, ScheduleType } from '@/types'

const MEDICATION_FORMS: MedicationForm[] = [
  'TABLET',
  'CAPSULE',
  'LIQUID',
  'INJECTION',
  'INHALER',
  'DROPS',
  'TOPICAL',
  'OTHER',
]

const WEEKDAYS = [
  { label: 'Mon', value: 1 },
  { label: 'Tue', value: 2 },
  { label: 'Wed', value: 3 },
  { label: 'Thu', value: 4 },
  { label: 'Fri', value: 5 },
  { label: 'Sat', value: 6 },
  { label: 'Sun', value: 7 },
]

export default function MedicationFormWizard() {
  const { id } = useParams()
  const isEditing = !!id
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const { user } = useAuth()

  // Form State
  const [name, setName] = useState('')
  const [dosageValue, setDosageValue] = useState('')
  const [dosageUnit, setDosageUnit] = useState('mg')
  const [form, setForm] = useState<MedicationForm>('TABLET')
  const [instructions, setInstructions] = useState('')
  const [notes, setNotes] = useState('')
  const [startDate, setStartDate] = useState(new Date().toISOString().split('T')[0])
  const [endDate, setEndDate] = useState('')
  const [unitsPerDose, setUnitsPerDose] = useState('1')
  const [quantityRemaining, setQuantityRemaining] = useState('30')
  const [refillThreshold, setRefillThreshold] = useState('7')

  // Schedule State (For new medication)
  const [scheduleType, setScheduleType] = useState<ScheduleType>('DAILY')
  const [times, setTimes] = useState<string[]>(['08:00'])
  const [selectedWeekdays, setSelectedWeekdays] = useState<number[]>([1, 2, 3, 4, 5])
  const [error, setError] = useState<string | null>(null)
  const [prescriptionText, setPrescriptionText] = useState('')
  const [draftMessage, setDraftMessage] = useState<string | null>(null)
  const [extractingDraft, setExtractingDraft] = useState(false)

  // Fetch existing if editing
  const { data: existingMed, isLoading: loadingExisting } = useQuery({
    queryKey: ['medication', id],
    queryFn: () => medicationsApi.get(id!),
    enabled: isEditing,
  })

  useEffect(() => {
    if (existingMed) {
      setName(existingMed.name)
      setDosageValue(existingMed.dosageValue)
      setDosageUnit(existingMed.dosageUnit)
      setForm(existingMed.form)
      setInstructions(existingMed.instructions || '')
      setNotes(existingMed.notes || '')
      setStartDate(existingMed.startDate)
      setEndDate(existingMed.endDate || '')
      if (existingMed.unitsPerDose) setUnitsPerDose(existingMed.unitsPerDose.toString())
      if (existingMed.quantityRemaining) setQuantityRemaining(existingMed.quantityRemaining.toString())
      if (existingMed.refillThreshold) setRefillThreshold(existingMed.refillThreshold.toString())
    }
  }, [existingMed])

  const handleAddTime = () => {
    setTimes([...times, '12:00'])
  }

  const handleRemoveTime = (index: number) => {
    if (times.length > 1) {
      setTimes(times.filter((_, i) => i !== index))
    }
  }

  const handleTimeChange = (index: number, val: string) => {
    const updated = [...times]
    updated[index] = val
    setTimes(updated)
  }

  const toggleWeekday = (val: number) => {
    if (selectedWeekdays.includes(val)) {
      setSelectedWeekdays(selectedWeekdays.filter((d) => d !== val))
    } else {
      setSelectedWeekdays([...selectedWeekdays, val])
    }
  }

  const applyPrescriptionDraft = async (text: string) => {
    if (!text.trim()) {
      setDraftMessage('Paste prescription text first.')
      return
    }
    setExtractingDraft(true)
    setDraftMessage(null)
    try {
      const draft = await prescriptionsApi.createDraft(text)
      const medication = draft.medications[0]
      if (medication) {
        setName(medication.name)
        setDosageValue(medication.dosageValue)
        setDosageUnit(medication.dosageUnit)
        if (medication.form && MEDICATION_FORMS.includes(medication.form as MedicationForm)) {
          setForm(medication.form as MedicationForm)
        }
        if (medication.instructions) {
          setInstructions(medication.instructions)
        }
        if (medication.suggestedTimes?.length) {
          setTimes(medication.suggestedTimes)
        }
        setDraftMessage(`Draft applied. ${draft.warnings.join(' ')}`)
      } else {
        setDraftMessage(draft.warnings.join(' '))
      }
    } catch {
      setDraftMessage('Could not create a draft. You can still enter the medication manually.')
    } finally {
      setExtractingDraft(false)
    }
  }

  const handlePrescriptionDraft = async () => applyPrescriptionDraft(prescriptionText)

  const handlePrescriptionImage = async (file?: File) => {
    if (!file) return
    if (!file.type.startsWith('image/')) {
      setDraftMessage('Please select a prescription image (JPG, PNG, or WEBP).')
      return
    }
    if (file.size > 10 * 1024 * 1024) {
      setDraftMessage('Please choose an image smaller than 10 MB.')
      return
    }

    setExtractingDraft(true)
    setDraftMessage('Reading prescription image… this can take a few seconds.')
    try {
      const worker = await createWorker('eng')
      const { data } = await worker.recognize(file)
      await worker.terminate()
      const recognizedText = data.text.trim()
      if (!recognizedText) {
        setDraftMessage('No readable text was found. Try a brighter, sharper image or enter the medication manually.')
        return
      }
      setPrescriptionText(recognizedText)
      await applyPrescriptionDraft(recognizedText)
    } catch {
      setDraftMessage('Image reading failed. Try a clear, well-lit prescription image or paste the text manually.')
    } finally {
      setExtractingDraft(false)
    }
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setError(null)

    if (!name.trim()) {
      setError('Medication name is required')
      return
    }

    try {
      const medData = {
        name,
        dosageValue,
        dosageUnit,
        form,
        instructions: instructions || undefined,
        notes: notes || undefined,
        startDate,
        endDate: endDate || undefined,
        unitsPerDose: unitsPerDose ? parseFloat(unitsPerDose) : undefined,
        quantityRemaining: quantityRemaining ? parseFloat(quantityRemaining) : undefined,
        refillThreshold: refillThreshold ? parseFloat(refillThreshold) : undefined,
      }

      if (isEditing) {
        await medicationsApi.update(id!, medData)
      } else {
        const created = await medicationsApi.create(medData)
        // Create initial schedule for this medication
        await schedulesApi.create(created.id, {
          scheduleType,
          localTimes: times,
          weekdays: scheduleType === 'WEEKDAYS' ? selectedWeekdays : undefined,
          timezone: user?.timezone || 'UTC',
          reminderEnabled: true,
          responseWindowMinutes: 60,
        })
      }

      queryClient.invalidateQueries({ queryKey: ['medications'] })
      queryClient.invalidateQueries({ queryKey: ['todayDoses'] })
      navigate('/app/medications')
    } catch (err: any) {
      setError(err?.response?.data?.message || 'Failed to save medication')
    }
  }

  if (loadingExisting) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', py: 6 }}>
        <CircularProgress />
      </Box>
    )
  }

  return (
    <Box sx={{ py: 3, maxWidth: 700, mx: 'auto' }}>
      <Button
        startIcon={<ArrowBackIcon />}
        onClick={() => navigate('/app/medications')}
        sx={{ mb: 2 }}
      >
        Back to Medications
      </Button>

      <Paper variant="outlined" sx={{ p: 4, borderRadius: 3 }}>
        <Typography variant="h5" fontWeight={700} sx={{ mb: 1 }}>
          {isEditing ? 'Edit Medication' : 'Add New Medication'}
        </Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
          Set up dosing information and reminder schedule.
        </Typography>

        {error && <Alert severity="error" sx={{ mb: 3 }}>{error}</Alert>}

        {!isEditing && (
          <Paper variant="outlined" sx={{ p: 2.5, mb: 3, borderRadius: 2, bgcolor: 'background.default' }}>
            <Typography variant="subtitle1" fontWeight={600}>Prescription image or text assist</Typography>
            <Typography variant="body2" color="text.secondary" sx={{ mb: 1.5 }}>
              Upload a clear prescription image to read it automatically, or paste copied text. It creates an editable draft and never saves automatically.
            </Typography>
            <Button component="label" variant="outlined" startIcon={<PhotoCameraOutlinedIcon />} disabled={extractingDraft} sx={{ mb: 1.5 }}>
              Upload prescription image
              <input hidden type="file" accept="image/png,image/jpeg,image/webp" onChange={(event) => {
                void handlePrescriptionImage(event.target.files?.[0])
                event.target.value = ''
              }} />
            </Button>
            <TextField
              multiline minRows={2} fullWidth label="Prescription text"
              placeholder="Paracetamol 500 mg twice daily"
              value={prescriptionText} onChange={(e) => setPrescriptionText(e.target.value)}
            />
            <Button sx={{ mt: 1.5 }} variant="outlined" onClick={handlePrescriptionDraft} disabled={extractingDraft}>
              {extractingDraft ? 'Reading image…' : 'Create editable draft'}
            </Button>
            {draftMessage && <Alert severity="info" sx={{ mt: 1.5 }}>{draftMessage}</Alert>}
          </Paper>
        )}

        <Stack spacing={3} component="form" onSubmit={handleSubmit}>
          <TextField
            label="Medication Name"
            value={name}
            onChange={(e) => setName(e.target.value)}
            required
            fullWidth
            placeholder="e.g., Metformin, Lisinopril, Vitamin D"
          />

          <Grid container spacing={2}>
            <Grid item xs={6}>
              <TextField
                label="Dosage Amount"
                value={dosageValue}
                onChange={(e) => setDosageValue(e.target.value)}
                required
                fullWidth
                placeholder="e.g., 500, 10"
              />
            </Grid>
            <Grid item xs={6}>
              <TextField
                label="Dosage Unit"
                value={dosageUnit}
                onChange={(e) => setDosageUnit(e.target.value)}
                required
                fullWidth
                placeholder="mg, ml, mcg, puffs"
              />
            </Grid>
          </Grid>

          <Grid container spacing={2}>
            <Grid item xs={6}>
              <TextField
                select
                label="Form"
                value={form}
                onChange={(e) => setForm(e.target.value as MedicationForm)}
                fullWidth
              >
                {MEDICATION_FORMS.map((f) => (
                  <MenuItem key={f} value={f}>
                    {f}
                  </MenuItem>
                ))}
              </TextField>
            </Grid>
            <Grid item xs={6}>
              <TextField
                label="Start Date"
                type="date"
                value={startDate}
                onChange={(e) => setStartDate(e.target.value)}
                required
                fullWidth
                InputLabelProps={{ shrink: true }}
              />
            </Grid>
          </Grid>

          <TextField
            label="Instructions (Optional)"
            value={instructions}
            onChange={(e) => setInstructions(e.target.value)}
            fullWidth
            placeholder="e.g., Take after food with a glass of water"
          />

          <Grid container spacing={2}>
            <Grid item xs={4}>
              <TextField
                label="Units per Dose"
                type="number"
                value={unitsPerDose}
                onChange={(e) => setUnitsPerDose(e.target.value)}
                fullWidth
              />
            </Grid>
            <Grid item xs={4}>
              <TextField
                label="Quantity Available"
                type="number"
                value={quantityRemaining}
                onChange={(e) => setQuantityRemaining(e.target.value)}
                fullWidth
              />
            </Grid>
            <Grid item xs={4}>
              <TextField
                label="Refill Alert Threshold"
                type="number"
                value={refillThreshold}
                onChange={(e) => setRefillThreshold(e.target.value)}
                fullWidth
              />
            </Grid>
          </Grid>

          {!isEditing && (
            <Paper variant="outlined" sx={{ p: 2.5, borderRadius: 2, bgcolor: 'background.default' }}>
              <Typography variant="subtitle1" fontWeight={600} sx={{ mb: 2 }}>
                Reminder Schedule
              </Typography>

              <TextField
                select
                label="Schedule Frequency"
                value={scheduleType}
                onChange={(e) => setScheduleType(e.target.value as ScheduleType)}
                fullWidth
                sx={{ mb: 2 }}
              >
                <MenuItem value="DAILY">Every Day</MenuItem>
                <MenuItem value="WEEKDAYS">Selected Days of Week</MenuItem>
              </TextField>

              {scheduleType === 'WEEKDAYS' && (
                <Box sx={{ mb: 2 }}>
                  <Typography variant="caption" color="text.secondary" display="block" sx={{ mb: 1 }}>
                    Select Days:
                  </Typography>
                  <Stack direction="row" spacing={1} flexWrap="wrap">
                    {WEEKDAYS.map((day) => (
                      <Chip
                        key={day.value}
                        label={day.label}
                        clickable
                        color={selectedWeekdays.includes(day.value) ? 'primary' : 'default'}
                        onClick={() => toggleWeekday(day.value)}
                      />
                    ))}
                  </Stack>
                </Box>
              )}

              <Typography variant="caption" color="text.secondary" display="block" sx={{ mb: 1 }}>
                Reminder Times:
              </Typography>

              <Stack spacing={1.5}>
                {times.map((time, idx) => (
                  <Box key={idx} sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                    <TextField
                      type="time"
                      value={time}
                      onChange={(e) => handleTimeChange(idx, e.target.value)}
                      size="small"
                      sx={{ width: 160 }}
                    />
                    {times.length > 1 && (
                      <IconButton size="small" color="error" onClick={() => handleRemoveTime(idx)}>
                        <RemoveCircleOutlineIcon />
                      </IconButton>
                    )}
                  </Box>
                ))}
              </Stack>

              <Button
                startIcon={<AddCircleOutlineIcon />}
                size="small"
                onClick={handleAddTime}
                sx={{ mt: 1.5 }}
              >
                Add Another Time
              </Button>
            </Paper>
          )}

          <Button type="submit" variant="contained" size="large" sx={{ py: 1.5 }}>
            {isEditing ? 'Save Changes' : 'Create Medication & Schedule'}
          </Button>
        </Stack>
      </Paper>
    </Box>
  )
}
