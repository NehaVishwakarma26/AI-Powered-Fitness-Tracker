import React, { act, useState } from 'react';
import Box from '@mui/material/Box';
import { Button, FormControl, InputLabel, MenuItem, TextField, Select } from '@mui/material';
import { addActivity } from '../services/api';

const ActivityForm = ({ onActivitiesAdded }) => {

  const initialState= {
    type: "RUNNING",
    duration: '',
    caloriesBurned: '',
    startTime:'',
    additionalMetrics: {
        distanceKm:0,
        avgHeartRate:0,
        steps:0
    }
  };

const [activity, setActivity] = useState(initialState)

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const payload = {
        ...activity,
        duration: parseInt(activity.duration),
        caloriesBurned: parseInt(activity.caloriesBurned),
        additionalMetrics: {
          distanceKm: parseFloat(activity.additionalMetrics.distanceKm),
          avgHeartRate: parseInt(activity.additionalMetrics.avgHeartRate),
          steps: parseInt(activity.additionalMetrics.steps)
        }
      };

      await addActivity(payload);
      
      if (onActivitiesAdded) onActivitiesAdded();
      
      setActivity(initialState);
    } catch (error) {
      console.error("Failed to add activity:", error);
      alert("Error saving activity. Check if Gateway is running on port 8080.");
    }
  };

  return (
    <Box component="form" sx={{ mb: 4 }} onSubmit={handleSubmit}>
      <FormControl fullWidth sx={{ mb: 2 }}>
        <InputLabel id="activity-type-label">Activity Type</InputLabel>
        <Select
          labelId="activity-type-label"
          id="activity-type-select"
          label="Activity Type"
          value={activity.type}
          onChange={(e) => setActivity({ ...activity, type: e.target.value })}
        >
          <MenuItem value="RUNNING">Running</MenuItem>
          <MenuItem value="WALKING">Walking</MenuItem>
          <MenuItem value="CYCLING">Cycling</MenuItem>
        </Select>
      </FormControl>

      <TextField
        fullWidth
        label="Duration (Minutes)"
        type="number"
        sx={{ mb: 2 }}
        value={activity.duration}
        onChange={(e) => setActivity({ ...activity, duration: e.target.value })}
        required
      />

      <TextField
        fullWidth
        label="Calories Burned"
        type="number"
        sx={{ mb: 2 }}
        value={activity.caloriesBurned}
        onChange={(e) => setActivity({ ...activity, caloriesBurned: e.target.value })}
        required
      />


<TextField
  label="Start Time"
  type="datetime-local"
  value={activity.startTime}
  onChange={(e) => setActivity({...activity,startTime:e.target.value})}
  fullWidth
  InputLabelProps={{
    shrink: true,
  }}
/>

<TextField
label="Distance Covered"
type="number"
sx={{mb:2}}
value={activity.additionalMetrics.distanceKm}
onChange={(e)=>setActivity({...activity,additionalMetrics:{...activity.additionalMetrics,distanceKm:e.target.value}})}
/>

<TextField
label="Average Heart Rate"
type="number"
sx={{mb:2}}
value={activity.additionalMetrics.avgHeartRate}
onChange={(e)=>setActivity({...activity,additionalMetrics:{...activity.additionalMetrics,avgHeartRate:e.target.value}})}
/>

<TextField
label="Steps"
type="number"
sx={{mb:2}}
value={activity.additionalMetrics.steps}
onChange={(e)=>setActivity({...activity,additionalMetrics:{...activity.additionalMetrics,steps:e.target.value}})}
/>

      <Button variant="contained" type="submit" fullWidth>
        Submit Activity
      </Button>
    </Box>
  );
};

export default ActivityForm;