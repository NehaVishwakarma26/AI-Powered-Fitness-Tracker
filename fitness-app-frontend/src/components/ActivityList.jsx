import { CardContent, Grid, Typography,Card } from '@mui/material'
import React, { useEffect, useState } from 'react'
import { useNavigate } from 'react-router'
import { getActivities } from '../services/api'

const ActivityList = () => {

const [activities,setActivities]=useState([])
const navigate=useNavigate()

const fetchActivities=async ()=>{
    try{
const response=await getActivities();
setActivities(response.data)
    } catch (error) {
        console.error(error)
    }
}

useEffect(()=>{
fetchActivities();
},[])


  return (
    <Grid container spacing={2}>
{activities.map((activity,index)=>(
    <Grid>
<Card sx={{cursor:'pointer'}} onClick={()=>navigate(`/activities/${activity.id}`)} key={activity.id}>
<CardContent>
    <Typography variant='h6'>
{activity.type}
    </Typography>
     <Typography variant='h6'>
Duration:{activity.duration}
    </Typography>
     <Typography variant='h6'>
Calories Burned:{activity.caloriesBurned}
    </Typography>
</CardContent>
</Card>
        </Grid>
))}
    </Grid>

  )
}

export default ActivityList
