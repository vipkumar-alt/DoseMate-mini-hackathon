import { useState } from 'react'
import { Alert, Box, Button, Chip, Paper, Stack, TextField, Typography } from '@mui/material'
import SmartToyIcon from '@mui/icons-material/SmartToy'
import { assistantApi } from '@/api/assistant'

type Message = { role: 'You' | 'DoseMate'; text: string }
export default function AssistantPage() {
  const [input, setInput] = useState('')
  const [messages, setMessages] = useState<Message[]>([{ role: 'DoseMate', text: 'Hello! I can help you review your tracked medicines, reminders, and adherence.' }])
  const [loading, setLoading] = useState(false)
  const ask = async (text = input) => {
    if (!text.trim() || loading) return
    setMessages(m => [...m, { role: 'You', text }]); setInput(''); setLoading(true)
    try { const result = await assistantApi.chat(text); setMessages(m => [...m, { role: 'DoseMate', text: result.reply }]) }
    catch { setMessages(m => [...m, { role: 'DoseMate', text: 'I could not reach the assistant. Please try again.' }]) }
    finally { setLoading(false) }
  }
  const prompts = ['What medicines am I tracking?', 'Show my 7-day adherence', 'What should I do after a missed dose?']
  return <Box sx={{ py: 3, maxWidth: 760, mx: 'auto' }}>
    <Stack direction="row" spacing={1} alignItems="center" sx={{ mb: 1 }}><SmartToyIcon color="primary" /><Typography variant="h4" fontWeight={700}>AI Medication Assistant</Typography></Stack>
    <Typography color="text.secondary" sx={{ mb: 2 }}>A safe tracking assistant that uses your DoseMate data. It does not give medical advice.</Typography>
    <Alert severity="info" sx={{ mb: 2 }}>For dosage changes, side effects, or urgent health concerns, contact your doctor or pharmacist.</Alert>
    <Paper variant="outlined" sx={{ p: 2, minHeight: 320, borderRadius: 3 }}>
      <Stack spacing={2}>{messages.map((m, i) => <Box key={i} sx={{ alignSelf: m.role === 'You' ? 'flex-end' : 'flex-start', maxWidth: '85%', bgcolor: m.role === 'You' ? 'primary.main' : 'grey.100', color: m.role === 'You' ? 'primary.contrastText' : 'text.primary', p: 1.5, borderRadius: 2 }}><Typography variant="caption" fontWeight={700}>{m.role}</Typography><Typography>{m.text}</Typography></Box>)}</Stack>
    </Paper>
    <Stack direction="row" spacing={1} flexWrap="wrap" sx={{ my: 2 }}>{prompts.map(p => <Chip key={p} label={p} clickable onClick={() => ask(p)} />)}</Stack>
    <Stack direction="row" spacing={1}><TextField fullWidth label="Ask about your DoseMate plan" value={input} onChange={e => setInput(e.target.value)} onKeyDown={e => { if (e.key === 'Enter') ask() }} /><Button variant="contained" onClick={() => ask()} disabled={loading}>{loading ? 'Thinking…' : 'Send'}</Button></Stack>
  </Box>
}
